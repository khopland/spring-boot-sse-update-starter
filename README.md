# SSE Update

Transport-neutral Server-Sent Events for Spring Boot applications.

This repository contains a reusable Spring Boot starter extracted from a scalable SSE example. It provides:

- a domain-neutral update event API
- a transport SPI for JMS, Kafka, Redis, database logs, or custom messaging services
- an in-memory transport for development and single-instance deployments
- Spring MVC auto-configuration for the SSE endpoint, connection lifecycle, filtering, and heartbeats
- an optional provider-neutral JMS topic transport
- an optional JDBC event-log transport with per-instance cursors
- optional Micrometer metrics and a Spring Boot health indicator
- a Java task application and React client that consume the starter

The starter currently targets Spring Boot 4, Java 21, and Spring MVC.

## Modules

| Module | Purpose |
|---|---|
| `sse-update-core` | `SseUpdateEvent`, `SseUpdatePublisher`, and `UpdateEventTransport` |
| `sse-update-transport-local` | In-process broadcast for one application instance |
| `sse-update-transport-jms` | Provider-neutral JMS topic broadcast between application instances |
| `sse-update-transport-jdbc` | Append-only database broadcast log with a cursor per application instance |
| `sse-update-spring-boot-autoconfigure` | MVC endpoint, emitter registry, properties, lifecycle, and heartbeat |
| `sse-update-spring-boot-starter` | Dependency-only starter with Web MVC and the local transport |
| `examples/sse-update-sample` | Task API demonstrating starter usage |
| `examples/web` | React/TanStack Query sample client |

## Publish an update

Inject `SseUpdatePublisher` after adding the starter dependency:

```java
@RestController
class TaskController {
    private final TaskRepository repository;
    private final SseUpdatePublisher updates;

    TaskController(TaskRepository repository, SseUpdatePublisher updates) {
        this.repository = repository;
        this.updates = updates;
    }

    @PutMapping("/tasks/{id}")
    Task update(
            @PathVariable long id,
            @RequestHeader(value = "X-SSE-Client-ID", required = false) String clientId,
            @RequestBody UpdateTask input
    ) {
        var saved = repository.save(/* domain change */);
        updates.publish(new SseUpdateEvent(
                "tasks", "updated", saved.getId().toString(), clientId
        ));
        return saved;
    }
}
```

Clients connect to:

```text
GET /sse/updates?channels=tasks
X-SSE-Client-ID: <browser-generated-id>
Accept: text/event-stream
```

`originClientId` only prevents the browser that performed the mutation from receiving a redundant invalidation. It is not an authenticated identity and must not be used for authorization.

## Use another messaging system

Provide one `UpdateEventTransport` bean. Auto-configuration backs off from the local default:

```java
@Bean
UpdateEventTransport updateTransport(MessagingService messagingService) {
    return new UpdateEventTransport() {
        @Override
        public void publish(SseUpdateEvent event) {
            messagingService.publish("application-updates", event);
        }

        @Override
        public AutoCloseable subscribe(Consumer<SseUpdateEvent> consumer) {
            return messagingService.subscribe("application-updates", consumer);
        }
    };
}
```

Every running application instance must receive every event because each instance owns different SSE connections. A competing-consumer queue, where only one instance receives each message, is not sufficient.

## Configuration

```yaml
sse:
  update:
    enabled: true
    endpoint: /sse/updates
    heartbeat-interval: 15s
    connection-timeout: 30m
    max-connections: 10000
    client-id-header: X-SSE-Client-ID
    allow-client-id-query: true
    client-id-query-parameter: clientId
    channels-query-parameter: channels
    metrics-enabled: true
    health-enabled: true
```

Applications can replace `SseSubscriptionResolver` to derive allowed channels from their authentication and authorization model. The starter deliberately does not configure CORS globally.

## Use JMS between application instances

Add `sse-update-transport-jms` and the Spring Boot starter for your JMS provider, then select the transport:

```yaml
sse:
  update:
    transport: jms
    jms:
      destination: sse-updates
```

The adapter uses the application's `jakarta.jms.ConnectionFactory` and standard Spring JMS APIs. It does not depend on Artemis, ActiveMQ, or another provider at runtime. Each application instance creates its own non-durable topic subscriber, so every instance receives every update.

## Use a database between application instances

Add `sse-update-transport-jdbc` and select the transport:

```yaml
sse:
  update:
    transport: jdbc
    jdbc:
      stream: sse-updates
      poll-interval: 500ms
      batch-size: 100
      retention: 1h
      consumer-timeout: 2m
      cleanup-interval: 1m
      initialize-schema: false
```

The adapter appends each event to `sse_update_event`. Every running application instance has an independent row in `sse_update_consumer`, so this remains a broadcast rather than a competing-consumer queue.

Publishing uses Spring's transaction-aware `JdbcTemplate`. When the domain write and update event use the same `DataSource`, they commit or roll back together. Delivery from the log is at-least-once; consumers must tolerate duplicate event IDs.

Schema initialization is opt-in. Production applications should apply the bundled [`schema.sql`](sse-update-transport-jdbc/src/main/resources/com/github/khopland/sseupdate/jdbc/schema.sql) through their normal migration process. The schema is tested against PostgreSQL, with fast tests also running on H2 in PostgreSQL compatibility mode.

`consumer-id`, when configured, must be unique for every simultaneously running application instance. Leaving it empty generates a random instance identifier.

## Observability

When Micrometer is present, the starter registers:

- `sse.update.connections.active`
- `sse.update.events.sent`
- `sse.update.events.failed`

When Spring Boot health support is present, `sseUpdateHealthIndicator` reports connection and send counts. Neither Actuator nor a metrics backend is pulled into applications by the starter.

## Maven artifacts

All library modules produce normal, source, and Javadoc JARs with Maven publication metadata. Verify them locally with:

```bash
./gradlew publishToMavenLocal
```

The runnable applications are kept under `examples/` and are not published.

## Run the sample

Start PostgreSQL and the backend with the local transport:

```bash
docker compose -f examples/compose.yaml up -d postgres
./gradlew :sse-update-sample:bootRun
```

To demonstrate cross-instance JMS broadcast, start PostgreSQL and Artemis and enable the sample's JMS profile:

```bash
docker compose -f examples/compose.yaml up -d
./gradlew :sse-update-sample:bootRun --args='--spring.profiles.active=jms'
```

To use PostgreSQL itself as the broadcast transport:

```bash
docker compose -f examples/compose.yaml up -d postgres
./gradlew :sse-update-sample:bootRun --args='--spring.profiles.active=jdbc'
```

Start the frontend in another terminal:

```bash
cd examples/web
pnpm install
pnpm run dev
```

Open <http://localhost:3000/tasks> in two browser windows. A change in one window invalidates and refreshes the task query in the other.

## Verify

```bash
./gradlew test
cd examples/web && pnpm run build
```

The implementation plan is available in [`sse-spring-boot-starter-plan.html`](sse-spring-boot-starter-plan.html).
