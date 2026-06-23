# Fleet & slot booking system — microservices edition

The same project as the monolith version, split into six independently
deployable services. Same business rules, same REST/GraphQL/SSE surface for
clients — the difference is internal: each service owns its own data, and
they talk to each other over the network instead of in-process method calls.

## Services

| Service | Port | Owns | Talks to |
|---|---|---|---|
| `discovery-server` | 8761 | service registry (Eureka) | — |
| `api-gateway` | 8080 | routing | all four domain services |
| `vehicle-service` | 8081 | vehicle data, fuzzy search | — |
| `yard-service` | 8082 | slot data, slot status | — |
| `booking-service` | 8083 | booking data, rule engine, GraphQL, SSE | vehicle-service & yard-service (Feign), RabbitMQ (publish) |
| `audit-service` | 8084 | audit log | RabbitMQ (consume) |

Each domain service has its own Postgres database (`vehicle_db`, `yard_db`,
`booking_db`, `audit_db`) — colocated on one Postgres container for local
dev convenience, but logically and schema-wise fully separate, exactly as
they'd be on separate instances in production.

## What changed from the monolith, and why

- **No more JPA relations across entities.** `Booking` now stores
  `vehicleId`/`slotId` as plain columns, not foreign keys to entities in
  another service's database — because there's no way to join across two
  databases. `booking-service` fetches vehicle/slot details over HTTP
  (Feign) when it needs them.
- **The audit framework moved from an in-process Spring event to a
  RabbitMQ message.** This is the natural evolution of "event-based audit
  framework" once audit logging needs to live in its own service: instead
  of `ApplicationEventPublisher` + `@TransactionalEventListener` inside one
  app, `booking-service` publishes an `AuditMessage` to a topic exchange,
  and `audit-service` consumes it asynchronously and persists it. If
  `audit-service` is down, RabbitMQ holds the message until it comes back.
- **Service discovery instead of hardcoded URLs.** `booking-service` calls
  `vehicle-service` and `yard-service` by name (`@FeignClient(name =
  "vehicle-service")`), and Eureka + Spring Cloud LoadBalancer resolve that
  to an actual host:port at runtime. Scale `vehicle-service` to three
  instances and nothing in `booking-service` changes.
- **One entry point.** Clients (and you, testing with curl) talk to
  `api-gateway` on port 8080 only. It routes `/api/vehicles/**` to
  vehicle-service, `/api/slots/**` to yard-service, `/api/bookings/**` and
  `/graphql` to booking-service, `/api/audit/**` to audit-service.

## Running it locally

Build can't happen in this sandbox (no access to Maven Central here), so
pull this down to a machine with normal internet access.

```bash
docker compose up -d   # Postgres (4 logical DBs) + RabbitMQ
```

Then start each service in its own terminal, **in this order** (each one
needs the previous to be up so it can register/discover):

```bash
cd discovery-server && mvn spring-boot:run     # wait for http://localhost:8761 to load
cd vehicle-service   && mvn spring-boot:run    # new terminal
cd yard-service      && mvn spring-boot:run    # new terminal
cd booking-service   && mvn spring-boot:run    # new terminal
cd audit-service     && mvn spring-boot:run    # new terminal
cd api-gateway       && mvn spring-boot:run    # new terminal
```

Check the registry at `http://localhost:8761` — you should see all five
non-gateway... actually all six services listed once they've started.

RabbitMQ management UI: `http://localhost:15672` (guest/guest).

## Try it (all through the gateway, port 8080)

```bash
# Create a vehicle
curl -X POST localhost:8080/api/vehicles -H 'Content-Type: application/json' \
  -d '{"plateNumber":"MH12AB1234","type":"TRUCK","driverName":"Asha Patil"}'

# Create a slot
curl -X POST localhost:8080/api/slots -H 'Content-Type: application/json' \
  -d '{"yardName":"North Yard","slotNumber":"A1"}'

# Book it - booking-service fetches both over Feign, then runs the rule engine
curl -X POST localhost:8080/api/bookings -H 'Content-Type: application/json' \
  -d '{"vehicleId":1,"slotId":1}'

# Move it through its lifecycle - this also calls yard-service to flip slot status
curl -X PATCH "localhost:8080/api/bookings/1/status?status=CONFIRMED"
curl -X PATCH "localhost:8080/api/bookings/1/status?status=CHECKED_IN"

# Check the audit trail - this hit audit-service via RabbitMQ, not booking-service directly
curl "localhost:8080/api/audit?entityType=Booking&entityId=1"

# Fuzzy search on vehicle-service
curl "localhost:8080/api/vehicles/search?q=MH12AB123"

# Live status feed straight from booking-service, proxied through the gateway
curl -N localhost:8080/api/bookings/stream
```

GraphQL (GraphiQL at `http://localhost:8080/graphiql`, routed to
booking-service):

```graphql
query {
  bookings(status: PENDING) {
    id
    status
    vehicle { plateNumber }
    slot { yardName slotNumber }
  }
}
```

## Tests

```bash
cd booking-service && mvn test
```

Rule-engine tests are unchanged in spirit from the monolith — they test
pure policy logic against plain DTOs, no network calls, no Spring context.

## Honest limitations / next steps

- **Distributed transactions aren't handled.** If `booking-service` saves
  a booking and then the call to `yard-service` to flip slot status fails,
  you have an inconsistency. A real system would use a saga or an outbox
  pattern here — worth mentioning if asked about it, and worth building if
  you want to push this further.
- **N+1 calls in `GET /api/bookings`.** Listing bookings makes one Feign
  call to vehicle-service and one to yard-service *per booking*. Fine at
  small scale; the fix is batching (a GraphQL DataLoader, or a bulk
  `GET /api/vehicles?ids=1,2,3` endpoint).
- **SSE only reaches subscribers on the booking-service instance that
  received them.** With multiple booking-service instances behind the
  gateway, back this with Redis pub/sub instead of an in-memory list.
- **Audit delivery isn't guaranteed end-to-end.** The publish happens after
  the booking is saved but isn't wrapped in the same transaction as an
  outbox table, so a crash between "booking saved" and "message published"
  loses that one audit entry. An outbox table + a relay process closes
  this gap.

These aren't oversights — they're the standard list of things you trade
away when you split a monolith into services, and they're good material
for an interview conversation about *why* you'd choose one architecture
over the other for a given system.
