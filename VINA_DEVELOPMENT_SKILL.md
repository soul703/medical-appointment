# VINA USER SERVICE - PRO SENIOR BACKEND SKILL GUIDE

This document is the operating guide for senior backend work in the Vina User Service codebase. It is meant to be used for implementation, code review, debugging, and system design in a large production project.

## 0. AI Usage Contract

Any AI model reading this file should follow these rules:

- Treat this as a production engineering playbook, not a trivia document.
- Prefer the smallest correct change that fits the existing codebase style.
- Solve the business flow end to end, not layer by layer in isolation.
- Identify concurrency, failure, and performance risks before writing code.
- Preserve the existing architecture unless there is a clear production reason to change it.
- Keep code and explanation aligned with the source patterns in this project.
- Avoid invention when the source already shows the intended pattern.

### Output standard for AI assistance

When producing code or guidance, the AI should:

- state the controlling business flow first
- name the production risk being solved
- explain the design choice briefly
- prefer concrete steps over abstract theory
- include tests or validation steps when behavior changes

## 0.5 Core Production Doctrines - The Backbone That Everything Hangs On

These doctrines repeat throughout this handbook because they are not guidelines; they are law.

### Doctrine 1: Correctness state ownership

Every action must have one entity that controls correctness. Identify it first.

- A database unique constraint is stronger than an application check.
- A database version field is stronger than application concurrency assumption.
- A transactional write is stronger than eventual consistency hope.
- **Rule:** Never design a flow where correctness depends on order of events. Make correctness depend on database state.

### Doctrine 2: Concurrency first, not concurrency last

Design every flow as if it will be called concurrently, because in production it will be.

- Do not start with happy path. Start with: "What if 10 identical requests hit at the same time?"
- Duplicate request handling is not a edge case; it is the baseline.
- Database constraints are not optional; they are the guard.
- **Rule:** If you cannot explain how the flow behaves under concurrent identical requests, do not ship it.

### Doctrine 3: External dependency distrust

Never assume an external system works, responds in time, or succeeds once.

- gRPC can timeout.
- Kafka can be unreachable.
- Redis can disappear.
- Database connection pool can saturate.
- **Rule:** For every external call, define:
  - What happens if it times out?
  - What happens if it fails?
  - What happens if it succeeds but the network cuts before the response is received?

### Doctrine 4: Evidence-based debugging, never assumption-based

When production breaks, there is always evidence. Logs, database state, cache state, queue state.

- Do not guess.
- Do not assume.
- Trace evidence hop by hop until you find the root cause.
- **Rule:** If you cannot point to a log line, a database row, or a metric that proves your theory, you are guessing.

### Doctrine 5: Observability through business flow ownership

Code that you cannot trace is code that will fail in production and you will not know why.

- Every meaningful action should appear in logs with traceId.
- Every state transition should be inspectable (database, cache, queue).
- Every external call should be timed and measured.
- **Rule:** Before shipping, ask: "Can I see this request's entire journey from entry to exit?"

These five doctrines are not abstract. They shape every section that follows. When in doubt about a pattern, design choice, or debugging strategy, return to these five.

## 1. Project Style and Coding Rules

The source already defines the style that should be preserved.

### Naming and structure

- Controllers use domain plus `Controller`.
- Services use domain plus `ServiceImpl` for implementations.
- Repositories use domain plus `Repository`.
- Entities keep domain names.
- Factories use domain plus `Factory`.
- Abstract strategies use `Abstract[Domain]Service`.

### Method style

- Action methods use verb-first naming such as `login`, `signup`, `terminate`.
- Query methods use `findBy`, `get`, `check`, `is`.
- Validation methods use `verify`, `validate`, `confirm`.

### Code formatting

- Use 4-space indentation.
- Use K&R braces.
- Break long parameter lists across lines.
- Keep imports grouped and readable.
- Keep methods short enough to expose a single business purpose.

### Spring style

- Prefer constructor injection.
- Use `@RequiredArgsConstructor` when possible.
- Use `@Transactional` only where business state changes.
- Keep controllers thin and services authoritative.
- Keep repository logic focused on data access.

## 2. Problem Solving Playbook

When solving a task in this codebase, follow this sequence.

### Step 1 - Identify the business flow

Convert the request into one end-to-end business transaction.

- entry point
- state reads
- state writes
- validation steps
- external calls
- async side effects
- final response

### Step 2 - Find the controlling state

Identify what truly controls correctness.

- database record
- unique key
- version field
- cache entry
- token state
- event record

### Step 3 - Check concurrency first

Before writing code, define how the flow behaves under duplicate or concurrent input.

- duplicate request handling
- concurrent update handling
- retry safety
- idempotency requirement
- lock or version requirement

### Step 4 - Define failure behavior

For each dependency, define behavior when it fails.

- retry
- fallback
- fail closed
- degrade gracefully
- outbox or recovery path

### Step 5 - Evaluate performance cost

Measure the likely cost of the flow.

- DB hit count
- cache hit ratio
- network round trips
- blocking calls
- serialization cost
- query shape and index fit

### Step 6 - Choose the smallest safe implementation

Implement the narrowest change that preserves correctness and production behavior.

- reuse source patterns when they already fit
- avoid over-abstracting simple flows
- add extra protection only when the risk is real

**Doctrine Connection:** This playbook is the operational embodiment of the five core doctrines. Step 1 enforces Doctrine 1 (correctness state ownership). Step 3 enforces Doctrine 2 (concurrency first). Step 4 enforces Doctrine 3 (external dependency distrust). And every step, when executed consciously, creates the evidence trail needed for Doctrines 4 & 5 (evidence-based debugging and observability).

## 3. Senior Thinking Model

## 1. What This Project Already Teaches

The source already covers the baseline. Do not relearn these from scratch.

- Java Core, OOP, Collections, Exception handling, Optional.
- Spring Boot, Spring MVC, JPA, Validation, basic Security.
- REST API design with a layered controller-service-repository-entity structure.
- Kafka, Redis, gRPC usage at integration level.
- Docker, Git, PR workflow, reading large codebases.
- Factory, Strategy, Template Method, constructor injection.
- Logging, response wrapping, and common Spring patterns.

### Source-derived conventions worth keeping

- `UserController`, `PasswordController`, `AdminUserController` style naming.
- `UserServiceImpl`, `OtpServiceFactory`, `AbstractOtpService` style service naming.
- `@Slf4j`, constructor injection, and explicit transaction boundaries.
- Derived repository methods plus custom queries where necessary.
- Sensitive field handling through `@CryptoField`.

## 2. Senior Thinking Model

Senior backend engineers do not think in isolated layers. They think in end-to-end business transactions.

### The core rule

For every request, define and document:

- the full business flow from entry to final response
- the mandatory correctness steps
- the steps that can be async or eventual
- the concurrency risks and protection strategy
- the failure behavior for each dependency
- the performance cost of each hop
- the reason this design is chosen over alternatives

## 3. Real Business Flow Thinking

This is the missing production mindset if you only think in controller/service/repository fragments.

### Example: login as one production transaction

Design login as a single flow, not as separate classes:

1. request enters controller
2. payload is decrypted if needed
3. device is validated or assigned
4. user status is checked
5. password is verified
6. failed-login counter is read and updated safely
7. token is generated
8. login history is written
9. login event is published
10. encrypted response is returned

### Example: signup as one production transaction

1. validate and decrypt request
2. check duplicate identity
3. protect with database unique constraints
4. create user inside transaction scope
5. prepare OTP or verification state
6. publish downstream event if needed
7. return idempotent response

### What this changes

- You know where the transaction starts and ends.
- You know which steps must be atomic.
- You know which steps can be eventual.
- You design behavior, not just layers.

## 4. Concurrency and Race Condition Pattern

Auth and user systems fail most often on concurrency.

### Common race cases

- duplicate signup
- multi-login
- OTP resend spam
- token refresh race
- concurrent failed count update
- duplicate Kafka event emission
- Redis state inconsistency after write

### Unsafe pattern

```java
if (userRepository.existsByEmail(email)) {
    ...
}
userRepository.save(user);
```

That is not safe under concurrent requests.

### Production-safe pattern

- database unique key is the final guard
- optimistic lock when versioned state matters
- pessimistic lock when strict mutual exclusion is required
- duplicate key catch must be part of flow design
- distributed lock only when database protection is not enough

### Concurrency checklist

- Duplicate request handling is defined.
- Concurrent update safety is defined.
- Duplicate event publishing is handled.
- Retry side effects are safe or blocked.
- Read-before-write checks are never treated as the final guard.

**Doctrine 1 & 2 enforcement:** This section operationalizes Doctrine 1 (correctness state ownership) by making database constraints the guard, not application logic. It operationalizes Doctrine 2 (concurrency first) by requiring that every flow design must consider duplicate and concurrent requests as the baseline, not edge cases.

## 5. Failure Design and Resilience

Distributed systems do not guarantee success. Senior design must define failure behavior.

### Required failure decisions for every dependency

- gRPC timeout behavior is defined.
- Kafka send failure recovery is defined.
- Redis outage behavior is defined.
- DB commit and event publish inconsistency recovery is defined.
- KMS outage behavior is defined as fail-closed or safe degradation.

### Required production tools

- bounded retry
- exponential backoff and jitter
- timeout and deadline control
- circuit breaker
- fallback or degraded mode
- idempotent consumer design
- outbox pattern for reliable event publishing

### Practical rule

Logging an exception is not failure design. Failure design means you already decided what the system does when a dependency fails.

**Doctrine 3 enforcement:** Every external dependency call (gRPC, Kafka, Redis) must have explicit failure handling defined before code is written. This section operationalizes Doctrine 3 (external dependency distrust) by treating failure as the baseline design question, not an afterthought.

## 6. Performance Thinking

Senior backend code is not only correct; it is also efficient under scale.

### Evaluate per request

- DB hit count per request is known.
- N+1 query risk is checked.
- gRPC blocking cost is bounded.
- Redis use reduces load instead of adding hops.
- Connection pool saturation risk is measured.
- Serialization and encryption cost is understood.

### Common bottlenecks in auth/user services

- repeated JPA lookups in one request
- lazy loading causing hidden queries
- blocking gRPC chains
- large payload encryption/decryption cost
- Kafka backpressure on write-heavy flows
- Redis round trips that do not reduce total cost

### Performance checklist

- query count is intentional
- indexes match query shape
- pagination scales with table size
- cache has a clear purpose
- pool sizing matches traffic profile
- payload size is controlled

### 6.1 Performance Measurement Baselines

Performance is not conceptual; it is measured.

#### Acceptable database round trips per auth request

- Single login: 2-4 queries (user lookup, password check, optional session lookup, optional event write).
- If you see 10+ queries, investigate N+1 or unnecessary eager loads.
- Benchmark: on modern hardware with connection pooling, 1 query = ~1-5ms; 4 queries = ~10ms total.
- Warning sign: if a single controller endpoint makes >50 distinct database calls, redesign data loading.

#### gRPC dependency deadline target

- Set gRPC deadline to 2-3 seconds for internal services (KMS, Membership, AppConfig).
- If average latency is >500ms per service, add circuit breaker or fallback.
- If 99th percentile latency is >1.5 seconds, investigate slow endpoint or network saturation.
- Never chain 5+ gRPC calls in a single request without parallel execution.

#### Redis call cost vs benefit

- Redis call time: ~1ms per operation (network + processing).
- Database query time: ~5-50ms (disk I/O, query complexity).
- Rule: use Redis only if it saves 2+ database hits or protects a hot path that would cause pool saturation.
- If you cache a result that is fetched once per user per day, Redis adds cost, not benefit.
- Measure cache hit ratio: below 70% hit ratio, Redis is not earning its cost.

#### Encryption/decryption cost impact

- AES-256 encryption of 1KB takes ~0.1ms on modern CPUs.
- Decrypting 100KB payload (e.g., request body) takes ~10ms.
- If request payload averaging >50KB and encrypted, decryption adds 5ms+ per request; consider compression.
- Monitor: if decryption is >5% of total request latency, investigate payload size or encryption frequency.

#### HikariCP connection pool saturation warning signs

- Active connections approaching pool max (default 10 for test, 20-50 for production).
- Connection acquisition time increasing (check Hikari metrics).
- If waiting for connection time exceeds query time, pool is too small.
- Rule: pool size = (core_threads + (num_cpu \* 2)) + buffer; for 8 CPU, ~20-25 connections.
- Warning: if you see timeout acquiring connection, requests are blocked on pool exhaustion, not slow queries.

#### Kafka producer latency warning signs

- Producer `send()` should complete in <100ms under normal conditions.
- If batching, batch timeout should be 10ms; adjust batch size only if throughput is too high.
- If producer latency >500ms, check broker lag, network, or batching config.
- Monitor: produce latency by topic; if one topic is 5x slower, investigate broker rebalance or consumer lag.

## 7. Database Production Engineering

This is a major senior-level gap if you only use the database as storage.

### Transaction isolation

Know the practical effects:

- READ UNCOMMITTED
- READ COMMITTED
- REPEATABLE READ
- SERIALIZABLE

Know the anomalies:

- dirty read
- non-repeatable read
- phantom read

```java
@Transactional(isolation = Isolation.READ_COMMITTED)
public void processSignup(...) {
    ...
}
```

### Locking

Know:

- optimistic locking with `@Version`
- pessimistic locking
- `SELECT ... FOR UPDATE`

Use them for:

- concurrent wallet updates
- login failure count updates
- OTP state transitions
- duplicate-sensitive flows

### Unique constraint as final guard

Do not trust pre-checks alone.

Use the database to enforce uniqueness and handle `DataIntegrityViolationException` as part of the business flow.

### Index and query thinking

Know:

- B-tree index behavior
- composite index order
- selectivity
- full scan vs index scan
- `EXPLAIN ANALYZE`

### Deadlock

Know how lock order, transaction length, and access pattern create deadlock.

### Pagination

Know when to use:

- offset pagination
- keyset pagination

Offset pagination often becomes expensive on large tables.

## 8. Observability and Debugging

Senior engineers debug production from evidence, not guesswork.

### What to read fast

- stack traces
- exception chains
- request logs
- SQL logs
- Kafka consumer errors
- Redis state and TTLs

### What to trace

- `traceId`
- `requestId`
- `userId`

Use MDC consistently where request correlation matters.

### What to detect

- N+1 query problems
- slow queries
- query spam
- retry storms
- poisoned Kafka messages
- cache inconsistency

**Doctrine 4 & 5 enforcement:** This section operationalizes Doctrine 4 (evidence-based debugging) by requiring that every investigation starts with logs, traces, and state queries, never with assumptions. It operationalizes Doctrine 5 (observability through business flow ownership) by requiring that every action be observable and traceable through traceId and business context.

## 9. Security Engineering for Auth Systems

This domain is authentication and user management, so security is part of the core design.

### Security checklist

- brute force defense
- lockout or cooldown after repeated failures
- replay prevention
- duplicate OTP protection
- token revocation strategy
- device binding when required
- sensitive log masking

### Core practices from the source

- SHA256-based password hashing
- `@CryptoField` for sensitive fields
- JWT access/refresh token lifecycle
- whitelist and blacklist checks
- mTLS for internal service calls

## 10. API and Service Design

### Controller style

- keep controllers thin
- validate input early
- decrypt or verify payload format early
- delegate to service layer
- return `ResponseEntity<ResponseT<T>>`

### Service style

- keep business logic in service
- use constructor injection
- use `@Transactional` intentionally
- separate sync request work from async side effects

### Repository style

- use derived queries where simple
- use custom queries where necessary
- keep query shape aligned with index design
- avoid hiding performance problems behind convenience methods

### Entity style

- keep entity focused on persistence
- use lazy relations by default
- use `@CryptoField` for sensitive fields
- keep timestamps consistent

## 10.1 Real Class Dissection Against the Vina Source

Use the actual source classes as reference points when solving new work.

### Classes that already show good senior structure

- `UserController` keeps HTTP handling thin and delegates business logic.
- `LoginController` follows the same separation and keeps the request path focused.
- `OtpController` centralizes OTP operations and uses a factory for strategy selection.
- `OtpServiceFactory` contains selection logic and isolates branching from callers.
- `AbstractOtpService` provides common behavior for OTP variants.
- `SmsOtpService` and `VirtualOtpService` show how concrete strategies should stay focused on one variant.
- `UserServiceImpl` is the business orchestration point and should remain the main place for transaction flow control.

### Risk patterns to watch in the source

- controller methods that become too large and start mixing HTTP, validation, and business orchestration
- service methods that perform too many unrelated side effects without a clear transaction boundary
- repository calls used as a correctness guard instead of a data access layer
- event publishing that is not protected by a recovery pattern
- cache usage that assumes Redis is always available

### Refactor direction when improving source code

- push orchestration into service methods, not controllers
- keep strategy selection inside factories
- keep concrete OTP or auth variants small and focused
- protect sensitive state transitions with transaction and concurrency rules
- add recovery or outbox logic when external side effects must not be lost

## 10.1.1 Common Red Flags When Reviewing the Existing Vina Source

Code smell detection is part of senior review skill.

### Red flag 1: Method longer than 100 lines

If a method spans more than ~100 lines, it likely does too much.

Example risk: a service method that does validation + database + Kafka + Redis + error logging all in one scope makes it hard to test, reason about, and change.

Action: extract cohesive sub-methods or delegate to collaborators.

### Red flag 2: Service method mixing DB, Kafka, Redis without explicit failure split

If a method reads from DB, publishes to Kafka, and updates Redis in one transaction scope, but one of them fails, what happens?

Example risk:

```java
@Transactional
public void processLogin(LoginRequest req) {
    User user = userRepository.findById(...);
    userRepository.save(user);  // DB commit will happen
    kafkaTemplate.send(...);    // but what if Kafka times out?
    redisTemplate.set(...);     // or this fails?
}
```

DB commits, Kafka fails, Redis fails. Inconsistency.

Action: split into DB transaction + async Kafka + fallback Redis or all-or-nothing design.

### Red flag 3: Exists check + save as correctness guard

```java
if (!userRepository.existsByEmail(email)) {
    userRepository.save(newUser);
}
```

Under concurrent requests, two threads can both pass the exists check and create duplicates.

Action: use database unique constraint + handle `DataIntegrityViolationException`.

### Red flag 4: Multiple repository saves without explicit transaction thought

```java
userRepository.save(user);
otpRepository.save(otp);
deviceRepository.save(device);
```

If an error occurs between saves, partial state is written.

Action: ensure this is inside a single `@Transactional` method or design for eventual consistency.

### Red flag 5: Remote call (gRPC, HTTP) inside long database transaction

```java
@Transactional
public void signup(SignupRequest req) {
    User user = userRepository.save(newUser);

    String kmsResult = kmsClient.call(...);  // gRPC to KMS, could hang for seconds

    userRepository.save(user);
    return;
}
```

If KMS times out, the database connection is held, locks are held, and thread is blocked.

Action: move remote calls outside the transaction or add explicit timeout and fallback.

### Red flag 6: Redis cache used as mandatory state

```java
String cached = redisTemplate.opsForValue().get("user:" + id);
if (cached == null) {
    throw new UserNotFoundException();
}
```

If Redis disappears, the app fails.

Action: Redis should be optimization; fall back to database if cache misses.

### Red flag 7: Kafka publish directly after DB save without recovery

```java
userRepository.save(user);
kafkaTemplate.send(topic, event);  // fire and forget
```

If Kafka fails, DB has the change but no event is published.

Action: use outbox pattern or confirm publish success before returning.

### Red flag 8: Broad catch swallowing production evidence

```java
try {
    riskyOperation();
} catch (Exception ex) {
    log.warn("error");  // no stack trace
}
```

Production incidents become hard to trace.

Action: log full exception, only catch specific exceptions, or re-throw with context.

### Red flag 9: Repeated repository reads of the same entity

```java
User user1 = userRepository.findById(id);
doSomething(user1);

User user2 = userRepository.findById(id);  // same entity fetched again
doMore(user2);
```

Extra query cost, possible stale data mismatch.

Action: reuse the first fetch or design clearly why a refetch is needed.

### Red flag 10: Missing traceId or requestId in critical logs

```java
log.info("User signup completed");
```

In production with 1000 requests/sec, which request is this? Hard to correlate.

Action: use MDC to add traceId to all logs:

```java
MDC.put("traceId", request.getTraceId());
log.info("User signup completed");
```

### Red flag 11: Retrying side effects without idempotency

```java
@Retryable
public void publishEvent(Event event) {
    kafkaTemplate.send(topic, event);  // if this retries, duplicate event
}
```

Action: ensure consumer is idempotent or dedup on producer side.

### Red flag 12: Silently catching transaction failures

```java
try {
    userRepository.save(user);
} catch (DataIntegrityViolationException ex) {
    // swallow, continue
}
```

If this is a real error (not expected duplicate), it hides corruption.

Action: log, make the catch intentional, or design duplicate as expected retry.

## 10.2 Concrete Implementation Templates

Senior skill must include code skeletons, not only concepts.

### Optimistic locking template

```java
@Entity
public class UserLoginState {

    @Id
    private Long id;

    @Version
    private Long version;

    private Integer failedCount;
    private LocalDateTime lockedUntil;
}
```

Use optimistic locking when multiple requests may update the same business state and you want the database to detect concurrent modification.

### Retry template

```java
@Service
public class KmsClientService {

    @Retryable(
        retryFor = { RuntimeException.class },
        maxAttempts = 3,
        backoff = @Backoff(delay = 200, multiplier = 2.0)
    )
    public String decrypt(String cipherText) {
        return callKms(cipherText);
    }

    @Recover
    public String recover(RuntimeException ex, String cipherText) {
        throw new IllegalStateException("KMS unavailable", ex);
    }

    private String callKms(String cipherText) {
        ...
    }
}
```

Use retry only for failures that are likely transient and safe to repeat.

### Circuit breaker template

```java
@Service
public class ExternalUserInfoClient {

    @CircuitBreaker(name = "userInfoClient", fallbackMethod = "fallbackUserInfo")
    public UserInfoResponse fetchUserInfo(String userId) {
        return remoteCall(userId);
    }

    public UserInfoResponse fallbackUserInfo(String userId, Throwable ex) {
        return UserInfoResponse.degraded(userId);
    }
}
```

Use circuit breaker when a dependency can fail in bursts and should not repeatedly absorb traffic.

### Outbox pattern template

```java
@Entity
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String aggregateType;
    private String aggregateId;
    private String eventType;

    @Column(columnDefinition = "text")
    private String payload;

    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;
}
```

```java
@Service
public class OutboxWriter {

    @Transactional
    public void writeLoginEvent(LoginEventData data) {
        userRepository.save(...);
        outboxRepository.save(buildEvent(data));
    }
}
```

```java
@Service
public class OutboxPublisherJob {

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {
        List<OutboxEvent> events = outboxRepository.findTop100ByStatusOrderByCreatedAtAsc("PENDING");
        for (OutboxEvent event : events) {
            publish(event);
        }
    }
}
```

Use outbox when the database write and event publish must not diverge silently.

### Idempotent consumer template

```java
@Service
public class LoginEventConsumer {

    @KafkaListener(topics = "login-event", groupId = "login-group")
    @Transactional
    public void consume(LoginEvent event) {
        if (processedEventRepository.existsByEventId(event.getEventId())) {
            return;
        }

        handle(event);
        processedEventRepository.save(new ProcessedEvent(event.getEventId()));
    }
}
```

Use an idempotent consumer when Kafka or external systems may deliver the same message more than once.

### Auth Domain Combat Template 1: Distributed Login Lock

Login must not run concurrently for the same user (device, token issuance, failed count update).

```java
@Service
public class LoginLockService {

    private static final long LOCK_TIMEOUT_MS = 5000;

    public <T> T executeWithLock(Long userId, Callable<T> task) throws Exception {
        String lockKey = "login:lock:" + userId;
        String lockValue = UUID.randomUUID().toString();

        // Acquire lock atomically
        Boolean acquired = redisTemplate.opsForValue()
            .setIfAbsent(lockKey, lockValue, Duration.ofMillis(LOCK_TIMEOUT_MS));

        if (!acquired) {
            throw new LockAcquisitionFailedException("Login in progress");
        }

        try {
            return task.call();
        } finally {
            // Release only if we still own the lock (compare-and-delete)
            releaseLockSafely(lockKey, lockValue);
        }
    }

    private void releaseLockSafely(String lockKey, String expectedValue) {
        // Lua script to prevent releasing another thread's lock
        String script = "if redis.call('get', KEYS[1]) == ARGV[1] then "
                      + "return redis.call('del', KEYS[1]) "
                      + "else return 0 end";
        redisTemplate.execute(
            RedisScript.of(script, Long.class),
            List.of(lockKey),
            expectedValue
        );
    }
}
```

Use distributed login lock to serialize concurrent login attempts for the same user.

### Auth Domain Combat Template 2: Duplicate OTP Request Dedup

Users spam resend-OTP. Deduplicate at request level to prevent Kafka/email storms.

```java
@Service
public class OtpResendDedupService {

    private static final int DEDUP_WINDOW_SECONDS = 60;

    @Transactional
    public ResponseT<String> requestOtp(String email, String channel) {
        String dedupKey = "otp:resend:dedup:" + email + ":" + channel;

        // Check if request was already processed
        String existingRequestId = redisTemplate.opsForValue().get(dedupKey);
        if (existingRequestId != null) {
            // Return same OTP ID from cache; do not trigger new send
            log.info("Duplicate OTP resend request for {}, returning cached requestId", email);
            return ResponseT.of(ReturnCode.SUCCESS, existingRequestId);
        }

        // New request - generate OTP and record in dedup cache
        String requestId = UUID.randomUUID().toString();
        UserOtp otp = otpRepository.save(new UserOtp(email, channel, requestId));

        // Set dedup cache with TTL
        redisTemplate.opsForValue().set(
            dedupKey,
            requestId,
            Duration.ofSeconds(DEDUP_WINDOW_SECONDS)
        );

        // Publish event (exactly once due to dedup)
        kafkaTemplate.send(topic, new OtpRequestedEvent(email, channel, requestId));

        return ResponseT.of(ReturnCode.SUCCESS, requestId);
    }
}
```

Use OTP dedup to prevent duplicate email/SMS sends when users click resend multiple times.

### Auth Domain Combat Template 3: Token Revocation State Pattern

Token validity cannot be determined by token alone; it requires state lookup (whitelist/blacklist).

```java
@Entity
public class TokenRevocation {
    @Id
    private Long id;

    @Column(unique = true)
    private String tokenId;

    private Long userId;
    private LocalDateTime revokedAt;

    @Index
    private LocalDateTime expiresAt;  // TTL for cleanup
}

@Service
public class TokenValidator {

    @Transactional(readOnly = true)
    public boolean isTokenValid(String tokenId) {
        // Check token revocation list
        TokenRevocation revocation = revocationRepository.findByTokenId(tokenId);

        if (revocation != null) {
            log.info("Token revoked at {}", revocation.getRevokedAt());
            return false;
        }

        // Token not revoked; parse and check expiration
        Claims claims = parseToken(tokenId);
        return !claims.getExpiration().before(new Date());
    }

    @Transactional
    public void revokeToken(String tokenId, Long userId) {
        // Write revocation record
        TokenRevocation revocation = new TokenRevocation();
        revocation.setTokenId(tokenId);
        revocation.setUserId(userId);
        revocation.setRevokedAt(LocalDateTime.now());
        revocation.setExpiresAt(LocalDateTime.now().plusDays(30));
        revocationRepository.save(revocation);

        // Invalidate cache
        redisTemplate.delete("token:valid:" + tokenId);

        log.info("Token revoked for user {}", userId);
    }
}
```

Use token revocation state pattern so that token logout is immediate, not dependent on expiration.

### Auth Domain Combat Template 4: MDC Trace Logging Filter

Ensure every request has traceId in all logs, enabling production correlation.

```java
@Component
public class TraceIdFilter extends OncePerRequestFilter {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String TRACE_ID_MDC = "traceId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain chain) throws ServletException, IOException {
        String traceId = request.getHeader(TRACE_ID_HEADER);

        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString();
        }

        // Set MDC for all logging in this request
        MDC.put(TRACE_ID_MDC, traceId);
        response.setHeader(TRACE_ID_HEADER, traceId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(TRACE_ID_MDC);
        }
    }
}

// Usage in service
@Service
public class LoginService {

    @Transactional
    public ResponseT<LoginResponse> login(LoginRequest req) {
        String traceId = MDC.get("traceId");
        log.info("[{}] Login attempt for user {}", traceId, req.getEmail());

        // All logs in this flow will include [traceId] prefix
        ...
    }
}
```

Use MDC trace logging so that all logs for a single request flow are correlated by traceId.

### Auth Domain Combat Template 5: Safe Transactional Event Listener

Publish events only after transaction commit, preventing dangling events for rolled-back transactions.

```java
@Service
public class SafeEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void saveUserAndPublishEvent(User user) {
        userRepository.save(user);

        // Register event to publish after transaction commits
        // Spring calls this listener after @Transactional method completes successfully
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronizationAdapter() {
                @Override
                public void afterCommit() {
                    log.info("Transaction committed; publishing UserCreatedEvent");
                    eventPublisher.publishEvent(new UserCreatedEvent(user.getId()));
                    kafkaTemplate.send(topic, new UserCreatedAvroEvent(user));
                }

                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) {
                        log.warn("Transaction rolled back; suppressing event publish");
                    }
                }
            }
        );
    }
}

// Alternative: Use @TransactionalEventListener annotation
@Service
public class UserEventListener {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserCreated(UserCreatedEvent event) {
        log.info("Publishing user created event after commit");
        kafkaTemplate.send(topic, buildAvroEvent(event));
    }
}
```

Use safe transactional event listeners so that events are only published after database commit, preventing async consumers from processing incomplete transactions.

### Auth Domain Combat Template 6: Duplicate Key Exception Handler Pattern

Concurrent identical requests may both try to insert. Handle gracefully as part of normal flow.

```java
@Service
public class UserSignupService {

    @Transactional
    public ResponseT<SignupResponse> signup(SignupRequest request) {
        try {
            User newUser = new User();
            newUser.setEmail(request.getEmail());
            newUser.setPassword(hashPassword(request.getPassword()));
            newUser.setStatus(UserStatus.ACTIVE);

            User savedUser = userRepository.save(newUser);  // May throw on unique constraint

            return ResponseT.of(ReturnCode.SUCCESS, new SignupResponse(savedUser.getId()));

        } catch (DataIntegrityViolationException ex) {
            // Concurrent signup with same email hit unique constraint
            // This is expected business failure, not a bug

            if (isForeignKeyViolation(ex)) {
                log.error("Foreign key violation during signup", ex);
                return ResponseT.of(ReturnCode.INVALID_REQUEST, null);
            }

            if (isDuplicateKeyViolation(ex)) {
                log.warn("Duplicate user email during signup: {}", request.getEmail());

                // Optionally: attempt to fetch existing user and return
                User existing = userRepository.findByEmail(request.getEmail()).orElse(null);
                if (existing != null) {
                    return ResponseT.of(ReturnCode.DUPLICATE_USER, null);
                }

                return ResponseT.of(ReturnCode.DUPLICATE_USER, null);
            }

            throw ex;  // Unexpected violation
        }
    }

    private boolean isDuplicateKeyViolation(DataIntegrityViolationException ex) {
        return ex.getMessage() != null &&
               (ex.getMessage().contains("duplicate key") ||
                ex.getMessage().contains("Unique constraint"));
    }

    private boolean isForeignKeyViolation(DataIntegrityViolationException ex) {
        return ex.getMessage() != null &&
               ex.getMessage().contains("foreign key");
    }
}
```

Use duplicate key exception handlers so that concurrent identical requests result in proper business error, not 500 Internal Server Error.

## 10.3 Incident Scenario Drills

Train production reflex using concrete scenarios.

### Scenario: 10 signup requests with the same email

- Expected design: database unique constraint is the final guard; service treats duplicate key as normal business failure.
- Expected fix: add or verify unique index, keep request handling idempotent, avoid relying on existence checks alone.

### Scenario: Kafka sends the same event 3 times

- Expected design: consumer is idempotent and processes the event once.
- Expected fix: add processed-event tracking or dedup key, and make side effects safe to repeat.

### Scenario: Redis cache disappears during login

- Expected design: login still works from database and core auth state.
- Expected fix: cache becomes an optimization only, not a correctness dependency.

### Scenario: gRPC chain times out after 2 seconds

- Expected design: request has bounded deadline, fallback or fail-closed behavior is explicit.
- Expected fix: shorten dependency chain, add timeout, add graceful degradation or rejection.

### Scenario: DB deadlock happens while updating failed count

- Expected design: transaction scope is short, row access order is stable, retry or conflict handling exists.
- Expected fix: reduce lock window, use proper lock mode, re-evaluate state model.

### Scenario: Login retry duplicates token issuance

- Expected design: token generation is idempotent or safely versioned by session state.
- Expected fix: use token state control, dedup key, or session version guard.

## 10.4 Hands-On Validation and Test Strategy

Senior code must be verified against production assumptions.

### Concurrency test strategy

- run multiple concurrent requests against the same identity or state
- verify only one final business outcome exists
- verify duplicate requests do not create duplicate records

Example shape:

```java
@Test
void duplicateSignupShouldNotCreateTwoUsers() throws Exception {
    ExecutorService pool = Executors.newFixedThreadPool(10);
    ...
}
```

### Duplicate request test strategy

- send the same payload twice or more
- verify the response is stable or safely rejected
- verify no duplicate side effects are written

### External failure integration test strategy

- simulate gRPC timeout
- simulate Kafka publish failure
- simulate Redis unavailable
- simulate DB rollback path
- verify fallback or recovery path behaves as designed

### Transaction rollback test strategy

- force an exception after the primary database write
- verify the transaction rolls back cleanly
- verify no partial state remains

### Load and smoke validation strategy

- run a light load smoke test for critical flows
- monitor DB hit count, latency, and error rate
- verify pool saturation does not appear early
- verify logging is traceable under traffic

### Minimum validation checklist before merge

- happy path works
- duplicate path works
- concurrent path works
- failure path works
- rollback path works
- observability path works

## 10.5 Low-Level Internal Mechanics That Explain Production Behavior

Understanding why patterns work or fail is the gap between copying code and owning it.

### A1. Spring Transaction Proxy Mechanics

`@Transactional` is not magic. It is implemented as an AOP proxy.

- When you call a `@Transactional` method from outside, the proxy intercepts the call and wraps it in a transaction.
- **When you call a `@Transactional` method from within the same class (self-invocation), the proxy is bypassed.**
- The transaction commit happens when the method returns successfully.
- The transaction rollback happens automatically for `RuntimeException` or exceptions marked with `@Transactional(rollbackFor = ...)`.
- `checked exceptions` do not trigger rollback by default; you must configure it explicitly.

Common mistake:

```java
@Service
public class UserService {

    @Transactional
    public void outer() {
        inner();  // self-call bypasses proxy => inner() has NO transaction
    }

    @Transactional
    public void inner() {
        userRepository.save(...);  // no transaction wrapping
    }
}
```

Fix: inject `UserService` as a dependency or move `inner()` to another service.

Why this matters: devs think transaction is applied but the method runs without it. This causes lost updates, dirty reads, or duplicate writes.

### A2. Hibernate Persistence Context and Dirty Checking

JPA entities loaded in a `@Transactional` method are **managed by the Hibernate persistence context**.

- A managed entity is tracked for changes.
- Modifying a field on a managed entity does not need an explicit `save()` call.
- Hibernate performs **dirty checking** at flush time.
- Flush happens automatically before a `SELECT`, before `COMMIT`, or when you call `flush()` explicitly.
- The flush generates and executes `UPDATE` SQL for any fields that changed.

Common mistake:

```java
@Transactional
public void updateUser(Long userId) {
    User user = userRepository.findById(userId).orElseThrow();
    user.setLastLoginAt(LocalDateTime.now());  // field changed
    // no save() call
}
// Flush happens before commit => UPDATE is generated and executed
```

This is correct behavior, but it can cause **unintended updates** if a field is modified by accident.

Why this matters: devs think a field change is temporary, but it persists silently. This causes hard-to-debug data corruption.

### A3. Lazy Loading and Hidden Query Cost

JPA relations default to `LAZY` loading.

- A lazy relation is a Hibernate proxy, not the actual object.
- Accessing a lazy relation field outside the transaction context throws `LazyInitializationException`.
- Accessing a lazy relation field inside the transaction generates a query.

Common mistake (N+1):

```java
@Transactional
public List<UserDto> getAllUsers() {
    List<User> users = userRepository.findAll();  // 1 query
    return users.stream()
        .map(user -> new UserDto(
            user.getId(),
            user.getName(),
            user.getDeviceAssignments().size()  // 1 query per user => N queries
        ))
        .collect(toList());
}
```

If you have 100 users, this runs 101 queries instead of 1.

Fix: use `JOIN FETCH` in the query or pre-load with `@EntityGraph`.

Why this matters: hidden queries in loops cause latency spikes and database saturation.

### A4. Redis Atomic Primitive Understanding

Redis commands execute atomically on the server.

- `SETNX key value`: set only if key does not exist; returns 1 (success) or 0 (failure).
- `INCR key`: increment and return new value; atomic read-modify-write.
- `EXPIRE key seconds`: set TTL; does not reset the key.
- `SET key value EX seconds NX`: atomic set with TTL if absent.
- Lua scripts are atomic; all commands in the script run before other clients see any effect.

Distributed lock pattern:

```java
public boolean acquireLock(String lockKey, String lockValue, long ttlSeconds) {
    return redisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, Duration.ofSeconds(ttlSeconds));
}

public void releaseLock(String lockKey, String lockValue) {
    // compare and delete to avoid releasing another thread's lock
    redisTemplate.execute((RedisCallback<Boolean>) connection -> {
        // Lua script that does:
        // if redis.call("get", lockKey) == lockValue then
        //     return redis.call("del", lockKey)
        // else
        //     return 0
        // end
    });
}
```

Common mistake: timeout between acquiring lock and releasing it, or expired TTL without refresh, can cause the lock to disappear and two clients to proceed in parallel.

Why this matters: Redis locks only work if TTL is conservatively longer than operation time, or if the operation periodically refreshes the lock.

### A5. Kafka Delivery and Offset Reality

Kafka guarantees are **per partition**, not across the cluster.

- Producer `send()` success means the message was written to the broker, not that all replicas have it.
- Consumer `poll()` receives messages. Offset is not committed until you call `commitSync()` or `commitAsync()` or auto-commit triggers.
- If a consumer crashes after processing but before committing, the message will be redelivered to the consumer group.
- **At-least-once delivery is the guarantee; duplicates are possible.**

Correct consumer pattern:

```java
@KafkaListener(topics = "login-event")
@Transactional
public void consume(LoginEvent event) {
    if (processedEventRepository.existsByEventId(event.getEventId())) {
        return;  // already processed
    }
    handle(event);
    processedEventRepository.save(new ProcessedEvent(event.getEventId()));
    // auto-commit happens after method returns
}
```

Common mistake: assuming each message is delivered exactly once and skipping idempotency.

Why this matters: network hiccups and consumer restarts cause duplicates in production.

### A6. Tomcat Thread Model and Blocking Request Cost

Tomcat runs requests in a worker thread pool (default ~200 threads).

- Each HTTP request consumes one worker thread until the response is sent.
- If a request blocks (gRPC call, database query, Redis wait), the thread is blocked.
- If all threads are blocked, new requests queue. Response latency increases.
- Thread pool exhaustion is a hard limit; past that, requests time out or are rejected.

Blocking chain cost:

```
Login request
  => gRPC KMS call (500ms)
  => Database query (100ms)
  => Redis call (50ms)
= 650ms total
=> 1 thread blocked for 650ms
=> under 100 rps, ~7 threads in use (100 rps * 650ms / 1000)
=> at 300 rps with 200 threads, thread pool exhaustion
```

Common mistake: long gRPC chains or unoptimized database queries cause thread starvation.

Fix: measure blocking cost per dependency, set timeouts, parallelize where possible.

Why this matters: production latency spikes or unavailability under traffic often comes from thread pool saturation, not code bugs.

## 11. Why of Each Decision

Senior engineering is the ability to explain why a design choice exists.

### Required rationale points

- `ResponseT` is used to keep business return codes explicit and consistent.
- Factory is used to isolate strategy selection from callers.
- Events are published to decouple slow or optional downstream work.
- TTL is chosen to balance freshness and load.
- gRPC deadlines are used to bound dependency latency.
- Redis is used only when it reduces total system cost or protects a hot path.
- Sync or async is chosen based on correctness, latency, and coupling.

### Good answers look like this

- `ResponseT` keeps business return codes explicit and consistent.
- Factory isolates strategy selection from callers.
- Event publishing decouples slow or optional downstream work.
- TTL balances freshness and load.
- gRPC deadlines prevent dependency latency from leaking into request latency.

If you cannot explain the why, you are copying a pattern instead of owning it.

## 12. Large Project Review Checklist

Use this before merging backend code.

### Correctness

- business flow is complete end-to-end
- duplicate requests are safe
- concurrency race is handled
- database constraints exist for invariants
- failure behavior is defined

### Resilience

- external calls have timeouts
- retries are bounded
- fallback path is clear
- outbox or equivalent exists where needed

### Performance

- query count is known
- indexes support the query pattern
- cache has a clear reason
- payload size is controlled
- pool saturation risk is considered

### Security

- sensitive data is not logged
- tokens can be revoked
- replay is considered
- brute force is covered

### Operability

- logs are traceable
- SQL can be inspected
- Kafka lag can be diagnosed
- Redis state can be inspected

## 12.1 Production Incident Forensic Workflow - Evidence Interpretation Tree

When production breaks, start with symptoms and trace evidence. Use this tree to interpret evidence and narrow root cause.

### Forensic Rule

**Never guess. Follow the evidence tree. Stop guessing when you can point to a log line or database row that proves your theory.**

### Duplicate Signup Root Cause Tree

**Symptom:** Two user records with the same email exist.

**Step 1 - Check database state:**

```
Check: SELECT * FROM user WHERE email = ? ORDER BY created_at;
```

If records differ significantly in other fields:
→ Different requests produced different data → go to Step 2 (not a simple duplicate).

If records are nearly identical:
→ Likely the same request was processed twice → go to Step 2A (replay or retry).

**Step 2 - Check timestamps:**

```
Check: Note time difference between created_at of record 1 and record 2.
```

If time difference < 100ms:
→ Concurrent requests arrived nearly simultaneously → go to Step 3A.

If time difference > 1 second:
→ Separate requests, likely retry → go to Step 3B.

**Step 3A - Concurrent arrival hypothesis:**

Check: `SELECT * FROM pg_locks WHERE relation = 'user';` (DB locks during concurrent requests)

Check controller logs for two requestIds with same email, timestamps within 100ms:

```
[traceId-1] POST /signup email=test@example.com
[traceId-2] POST /signup email=test@example.com  (10ms later)
```

If YES → Both requests passed pre-check, hit unique constraint, one failed:

- Check: Does service retry on duplicate key? If yes → Step 4A.
- Check: Does service return 409 to caller? If yes → Caller should retry (upstream retry problem).

If NO → Requests came from different sources (gateway load balance, test, etc.):

- Check: Is there a unique constraint on email? If NO → Add it and investigate why it was missing.
- If YES → Constraint exists but duplicates still present; investigate race window.

**Step 3B - Retry hypothesis:**

Check application logs for retry logic:

```
[traceId-1] User signup attempt
[traceId-1] Database error: connection timeout
[traceId-1] Retrying signup
[traceId-1] Retry successful
```

If found → Same request retried by app logic:

- Check: Is retry idempotent? Does it check existing user before inserting?
- If NO idempotency → Add duplicate key exception handler.

Check gateway/upstream retry logs:

```
Upstream retry: POST /signup -> 503, retry count 1
Upstream retry: POST /signup -> 503, retry count 2
```

If found → Upstream sent same request twice:

- Service received two identical requests → Check Step 4B (duplicate dedup).

**Step 4A - Concurrent request, service retry:**

Check service code: Does service catch duplicate key and retry?

```java
try {
    userRepository.save(user);
} catch (DataIntegrityViolationException) {
    log.warn("Duplicate signup, retrying...");
    return repository.findByEmail(email);  // Retry
}
```

If retry code exists:

- Check: Does second insert succeed or fail? If second insert shows different ID → First insert was rolled back, retry succeeded.
- Verify: Is unique constraint present? If yes → Design is correct (constraint guards against race, retry provides recovery).

**Step 4B - Duplicate dedup:**

Check database state:

```sql
SELECT traceId, created_at FROM audit_log WHERE action='signup' AND email=?;
```

If two rows with same traceId:
→ Same request processed twice (dedup missing).
→ Add dedup cache: `signup:dedup:${email}:${timestamp}`.

If two rows with different traceIds:
→ Actually separate requests.
→ Check: Why did both succeed despite unique constraint?
→ Answer: Constraint missing or race window too wide.

**Conclusion actions:**

- If concurrent race detected: Verify unique constraint exists.
- If upstream retry detected: Implement idempotent consumer or duplicate dedup.
- If service retry loop: Verify it recovers correctly.

### Duplicate Token/Login Session Root Cause Tree

**Symptom:** User has two active tokens from a single login request.

**Step 1 - Check database state:**

```sql
SELECT token_id, issued_at, user_id FROM token WHERE user_id = ? ORDER BY issued_at DESC LIMIT 10;
```

If two tokens with issued_at < 1 second apart:
→ Issued nearly simultaneously → go to Step 2A (concurrent token generation).

If tokens have exact same issued_at:
→ Likely same transaction produced two tokens → go to Step 2B (duplicate within transaction).

**Step 2A - Concurrent login hypothesis:**

Check application logs:

```
[traceId-1] Login: processing for user@example.com
[traceId-2] Login: processing for user@example.com (500ms later)
```

If found:
→ Two separate login requests proceeded concurrently.
→ Check: Did both reach token generation?
→ Check: Does service use login lock? If no → Add distributed login lock (see combat template).
→ Check: Did Redis cache cause refresh race? Next: Step 3A.

**Step 2B - Duplicate within transaction hypothesis:**

Check service code for token generation:

```java
@Transactional
public LoginResponse login(LoginRequest req) {
    ...
    Token token1 = tokenService.generate();  // called twice?
    Token token2 = tokenService.generate();  // or same token saved twice?
    ...
}
```

If service calls token generation twice:
→ Code bug; fix by calling once.

If token saved twice:
→ Check: Is save() idempotent? If transactional, duplicate save on rollback?

**Step 3A - Refresh race hypothesis:**

Check Redis session cache:

```
redis> GET session:${userId}
token_v1
```

Check application logs for refresh calls:

```
[traceId-1] Login initiated
[traceId-3] Token refresh initiated (during login)
```

If refresh overlapped with login:
→ Refresh generated token while login was generating token.
→ Check: Do both succeed? If yes → Design flaw (no mutual exclusion).
→ Fix: Add login lock to serialize login + refresh + failed-count updates.

**Conclusion actions:**

- If concurrent login detected: Add distributed login lock.
- If refresh race detected: Extend lock to cover refresh.
- If duplicate within transaction: Fix code to call token generation once.

### Missing Kafka Event Root Cause Tree

**Symptom:** Expected event not found in Kafka topic or consumer didn't process it.

**Step 1 - Verify triggering action succeeded:**

Check application logs:

```
[traceId-1] User signup completed successfully
OR
[traceId-1] User signup failed
```

If failed:
→ Action didn't complete → No event expected. Check if business failure is being handled correctly.

If succeeded → go to Step 2.

**Step 2 - Check if event was written to DB:**

If using outbox pattern:

```sql
SELECT * FROM outbox WHERE aggregate_type='user' AND aggregate_id=? ORDER BY created_at;
```

If no row:
→ Service didn't write outbox → go to Step 3A (service didn't publish).

If row exists and status=PUBLISHED:
→ Publisher job claimed it published → go to Step 3B (producer didn't send).

If row exists and status=PENDING:
→ Publisher job hasn't run yet or failed → go to Step 3C (publisher backlog).

If direct publish (no outbox):
→ go to Step 3B (check producer logs).

**Step 3A - Service didn't publish hypothesis:**

Check service code:

```java
@Transactional
public void signup(SignupRequest req) {
    userRepository.save(user);
    kafkaTemplate.send(topic, event);  // called?
}
```

If publish call is inside @Transactional but after save:
→ Check: Was exception thrown after save but before publish?
→ Check logs for exception between save and publish.

If publish call is NOT present:
→ Feature not implemented; add event publishing.

**Step 3B - Producer didn't send hypothesis:**

Check Kafka producer logs:

```
[timestamp] Sending event to topic=signup-events
[timestamp] Send failed: timeout
OR
[timestamp] Send succeeded: partition=0 offset=12345
```

If send failed:
→ Publisher didn't complete → Event never reached broker.
→ Check: Is there retry logic? Is event lost?
→ Action: Implement outbox pattern or at-least-once guarantee.

If send succeeded:
→ Event is in broker → go to Step 4 (consumer didn't process).

**Step 3C - Publisher job backlog hypothesis:**

Check: When did publisher last run?

```
SELECT timestamp FROM job_execution WHERE job_name='outbox_publisher' ORDER BY timestamp DESC;
```

If last run was hours ago:
→ Publisher is not running → Check scheduler logs.
→ Fix: Restart publisher job or debug why it's stalled.

**Step 4 - Consumer didn't process hypothesis:**

Check Kafka broker for event:

```bash
kafka-console-consumer --topic signup-events --from-beginning | grep <event-id>
```

If event not in broker:
→ Event never reached broker despite producer saying "sent". → Check broker logs for producer errors.

If event is in broker:
→ Event exists but consumer didn't process → go to Step 4A or 4B.

**Step 4A - Consumer lagging hypothesis:**

Check consumer lag:

```
kafka-consumer-groups --group user-service-group --describe | grep signup-events
```

If lag > 0:
→ Consumer is behind → Event will be processed when consumer catches up.
→ Check: Is consumer crashing? Is it processing slowly?

**Step 4B - Consumer processing failed hypothesis:**

Check consumer logs for the event timestamp:

```
[timestamp-event] Received event from Kafka
[timestamp-event] Processing failed: NullPointerException
```

If exception found:
→ Consumer threw exception → Event wasn't marked as processed.
→ Check: Is there error handling? Is event in dead-letter topic?

If no logs found:
→ Consumer didn't receive event or logs aren't reaching you.
→ Check: Is consumer running? Is it subscribed to the right topic?

**Conclusion actions:**

- If action didn't succeed: No event needed.
- If outbox not written: Fix service to write outbox.
- If producer failed: Check broker connectivity and error logs.
- If consumer lagging: Monitor consumer lag; fix if permanently behind.
- If consumer crashed: Fix consumer code and restart.

### Database Deadlock Root Cause Tree

**Symptom:** Transaction receives deadlock error; retry may succeed or fail persistently.

**Step 1 - Capture deadlock evidence:**

```
PostgreSQL: SELECT * FROM pg_locks WHERE NOT granted;
MySQL: SHOW ENGINE INNODB STATUS; (look for LATEST DETECTED DEADLOCK)
```

Note:

- Transaction 1 lock chain: table A → waiting for table B
- Transaction 2 lock chain: table B → waiting for table A

If lock cycle exists → Deadlock confirmed. Go to Step 2.

**Step 2 - Analyze lock order:**

Check application code for transaction 1:

```java
@Transactional
public void txn1() {
    userRepository.findById(1);       // Lock user row
    deviceRepository.findById(10);    // Lock device row
}
```

Check application code for transaction 2:

```java
@Transactional
public void txn2() {
    deviceRepository.findById(10);    // Lock device row first
    userRepository.findById(1);       // Try to lock user row -> DEADLOCK
}
```

If lock order differs between txn1 and txn2:
→ Root cause: inconsistent lock order.
→ Fix: Enforce stable lock order (e.g., always lock user before device).

If lock order is the same:
→ Root cause is not lock order → go to Step 3.

**Step 3 - Analyze transaction length:**

Check application logs for transaction timing:

```
[txn1-start] 12:34:56.000
[txn1-gRPC-call] 12:34:56.100  (external call blocking lock?)
[txn1-gRPC-return] 12:34:58.500
[txn1-end] 12:34:58.600
```

Calculate: Transaction length = end - start.

If transaction length > 5 seconds:
→ Transaction is holding locks too long.
→ Check: Is there external call inside @Transactional?
→ If yes → Move external call outside transaction or add timeout.

If transaction length < 1 second but deadlock persists:
→ Deadlock likely due to lock order or high contention → fix lock order.

**Step 4 - Analyze index selectivity:**

Check lock contention:

```sql
EXPLAIN ANALYZE SELECT * FROM user WHERE status = 'ACTIVE';
```

If query does full table scan:
→ Query locks all rows instead of specific row.
→ Fix: Add index on status column.

If query uses index but locks many rows:
→ Selectivity is poor.
→ Fix: Add more specific WHERE clause or improve index.

**Conclusion actions:**

- If inconsistent lock order: Enforce stable order in code.
- If long transaction: Move external calls outside transaction.
- If full scan: Add indexes to improve selectivity.

### Redis State Inconsistency Root Cause Tree

**Symptom:** Cache value differs from database, or cache missing when expected.

**Step 1 - Compare cache vs database:**

```
Redis: GET cache:user:123  -> "version_5"
Database: SELECT version FROM user WHERE id=123 -> version=10
```

If cache is older than database:
→ Database updated but cache wasn't invalidated → go to Step 2A.

If cache is newer than database:
→ Cache updated but database write failed → go to Step 2B.

If cache is empty but database has value:
→ Cache miss (expected if TTL expired) → go to Step 2C.

**Step 2A - Cache invalidation miss hypothesis:**

Check application code:

```java
@Transactional
public void updateUser(User user) {
    userRepository.save(user);
    // Missing: redisTemplate.delete("cache:user:" + user.getId());
}
```

If invalidation is missing:
→ Add cache invalidation after database write.

If invalidation exists, check logs:

```
[traceId-1] Updated user in DB
[traceId-1] Invalidating cache... FAILED (Redis unreachable)
```

If invalidation failed:
→ Design: Do you fail the business transaction if cache invalidation fails?
→ Consider: Is cache optional (fallback to DB) or mandatory?
→ If mandatory and invalidation failed, rollback database write.
→ If optional, log warning and continue (DB is source of truth).

**Step 2B - Database write failure hypothesis:**

Check application logs:

```
[traceId-2] Updating cache for user:123 to version_10
[traceId-2] Saving to database... FAILED (constraint violation)
```

If database write failed but cache was updated:
→ Cache now has uncommitted data.
→ Check: Does code have fallback? Does it retry?
→ Fix: Either (a) update cache after DB commit, or (b) invalidate cache if DB fails.

**Step 2C - Cache miss (TTL expired):**

Check Redis key TTL:

```
redis> TTL cache:user:123
(integer) -2   (key expired and evicted)
OR
(integer) 0    (key exists but no TTL)
```

If TTL=-2:
→ Key expired naturally; this is expected behavior.
→ Check: Does application fall back to database? If yes, behavior is correct.

If TTL=0:
→ Key set without TTL; it will persist forever.
→ Check: Is this intentional? If not, add TTL to set operation.

**Step 3 - Analyze write order race:**

Check application logs for timing:

```
[traceId-1] Database write at 12:34:56.100
[traceId-1] Cache update at 12:34:56.050  (before DB!)
```

If cache update happens before database write:
→ Race: Cache is updated, then DB write fails.
→ Fix: Update cache only after successful DB write (or use transactional listener).

If database write happens before cache update:
→ Race: DB succeeds, but cache update fails.
→ Fix: If cache failure is critical, rollback DB or use deferred invalidation.

**Conclusion actions:**

- If cache not invalidated: Add cache invalidation after DB write.
- If DB write failed but cache updated: Add proper error handling and retry logic.
- If TTL design flaw: Add appropriate TTL or update fallback logic.

## 13. Recommended Learning Order

If you want the highest ROI path to senior backend strength, learn in this order:

1. Database and transaction engineering.
2. Concurrency and idempotency.
3. Failure design and resilience.
4. Performance engineering.
5. Observability and debugging.
6. Security engineering.
7. System design and service boundaries.

## 13.1 Senior Decision Matrix for Common Backend Choices

When implementing a feature, you often face choice points. This matrix clarifies when to use each pattern.

### When to use optimistic lock vs pessimistic lock

**Use optimistic lock when:**

- State is frequently read, rarely conflicted (e.g., user profile).
- Concurrent update conflicts are acceptable, retry logic can handle them.
- You want minimal database lock contention.
- Example: `@Version` on User entity; on conflict, service retries the entire transaction.

**Use pessimistic lock when:**

- Strict serialization is required; conflicts are unacceptable (e.g., wallet balance).
- Conflict cost is high (e.g., oversell risk is not allowed).
- You can tolerate lock wait time in exchange for certainty.
- Example: `SELECT ... FOR UPDATE` when decrementing balance; blocks concurrent access.

**Use database unique constraint + duplicate catch when:**

- Identity uniqueness is the invariant (e.g., email, username).
- Duplicate is an expected part of normal flow (e.g., concurrent signups).
- Service should catch `DataIntegrityViolationException` and return appropriate business error.

### When to use Redis lock vs database lock

**Use Redis lock when:**

- Coordination must span multiple app nodes and database row lock is insufficient.
- Contention is low (lock hold time is milliseconds).
- Lock failure is recoverable (fail-fast is acceptable).
- Example: distributed rate-limiting or preventing duplicate async job execution across a cluster.

**Use database lock when:**

- Lock contention is predictable (you can measure lock hold time).
- Failure requires retry or fallback (fail-closed requirement).
- Data consistency is the invariant (lock must be durable).
- Example: `SELECT ... FOR UPDATE` for critical state transitions.

**Warning:** Redis lock requires a TTL conservatively longer than operation time, or periodic refresh. Expired lock can break mutual exclusion.

### When to use async event vs sync call

**Use async event (Kafka) when:**

- Side effect is not required for immediate correctness.
- Caller response does not depend on side effect result.
- Side effect can eventually happen or fail without cascading.
- Example: publish "user signup" event; UI returns immediately regardless of downstream processing.

**Use sync call when:**

- Caller response correctness depends on dependency result.
- Failure must be immediate and visible to the caller.
- Late-binding of dependency is required.
- Example: lookup user info from gRPC during login; response depends on success.

### When to use outbox pattern vs direct publish

**Use outbox pattern when:**

- Database write and event publication must not diverge silently.
- Failure tolerance is critical (you cannot lose the event).
- You can tolerate eventual consistency (event delivery delay of seconds).
- Example: user signup writes user row and outbox event in one transaction; separate job publishes.

**Use direct publish when:**

- Latency is critical (event must publish immediately).
- Failure can be tolerated (publish may fail; retry is caller's concern).
- Event is informational, not mandatory (loss does not corrupt data).
- Example: metrics or analytics events can be published directly without outbox.

### When to use retry vs fail-fast

**Use retry when:**

- Failure is likely transient (network glitch, temporary service hiccup).
- Operation is idempotent (retry is safe).
- Max retry count and backoff strategy are defined.
- Example: @Retryable on gRPC call with exponential backoff; fail after 3 attempts.

**Use fail-fast when:**

- Failure is likely permanent (invalid input, auth failure).
- Retrying has high cost or may cascade.
- Caller expects immediate feedback.
- Example: password verification failure; no retry, return immediately.

## 14. Senior Implementation Commandments

These are core rules earned from production failures. Commit them to memory.

### Commandment 1: Never trust pre-check as the final correctness guard

Before-write checks (exists, permission, quota) are hints, not guards.

Database constraints are the guard. Always catch and handle duplicate key exceptions as part of normal flow. Concurrent requests will always find a way around pre-checks.

### Commandment 2: Never add cache without proving the cost win

Every cache adds latency (hit time) and complexity (invalidation). Only add if it saves more than it costs.

Measure: if cache hit ratio < 70% or cache hit time > database query time / 2, remove it.

### Commandment 3: Never place remote latency inside a long database transaction

A blocked database connection holds resources and can cascade to deadlock.

Rule: external calls (gRPC, HTTP, Kafka) should not be inside @Transactional scope unless there is an explicit reason and a timeout is set.

### Commandment 4: Never publish critical external side effects without recovery

If the event is mandatory for consistency, you need outbox or equivalent. Fire-and-forget fails in production.

Rule: if the caller cares about the event being sent, guarantee delivery or fail the entire request.

### Commandment 5: Never merge code without thinking through duplicate, concurrent, and failure paths

Happy path is the minority of production. Code review must verify:

- Duplicate request handling is defined.
- Concurrent request safety is defined.
- Failure behavior is defined for each dependency.

### Commandment 6: Never debug by assumption

When production is broken, logs and state are the evidence. Do not guess.

Trace: controller logs → service logs → database state → cache state → Kafka logs. Stop guessing at the first concrete evidence.

### Commandment 7: Never add abstraction that hides business flow ownership

Generic helpers that work for many cases often hide flow logic so deep that debugging becomes a scavenger hunt.

Rule: business flow should be visible in a single service method, even if long. Prefer clear code to clever abstraction.

### Commandment 8: Never silently catch exceptions that indicate a real problem

`catch (Exception ex) { }` is production poison. If you catch it, log it fully and know why.

Rule: specific catches for expected cases. Broad catches only when you fully understand and can mitigate the problem.

### Commandment 9: Never assume one message is one operation

Kafka at-least-once means duplicates. Redis SETNX can lose the write under network partition. Database indexes can be missing.

Rule: idempotency is not optional. Design all side effects to be safely repeatable.

### Commandment 10: Never ship without production rollback and recovery thinking

If the code breaks production, can you roll it back? Can you recover state? What happens to in-flight requests?

Rule: before deployment, know your rollback path and recovery procedure.

## 14.5 The Mandatory Execution Loop - Every Backend Task Must Follow This

You are assigned a task (new feature, bug fix, optimization). Before you code, before you review, before you ship: execute this loop. This loop is the contract between you and production correctness.

### Phase 1 - Map Business Flow (Before Code)

Do not open IDE yet.

1. **Define what the feature does end-to-end.**
   - Entry point (API endpoint, event, scheduled job)
   - State reads (database, cache, external service)
   - State writes (database, event publish, cache update)
   - Validation steps (input, permission, resource limits)
   - External calls (gRPC, HTTP, Kafka)
   - Async side effects
   - Response returned to caller

   Example for login:
   - Entry: POST /login with email + password
   - Read: user row, failed_count, session state
   - Validate: email exists, password matches, account not locked
   - Write: session created, failed_count reset
   - External: Kafka publish login event
   - Response: token + user info

   Write this as one paragraph or diagram. If you cannot explain it in one flow, the design is not clear.

2. **Identify the controlling state for correctness.**
   - What ONE entity/field determines correctness?
   - For login: user.status must be ACTIVE (not LOCKED, not TERMINATED)
   - For signup: email unique constraint enforces no duplicate
   - For payment: payment version ensures no double-charge

   If you cannot answer "what is the controlling state?", the design is incomplete.

### Phase 2 - Identify Concurrency Threat (Before Code)

Assume your code will be called 100 times per second with identical inputs.

1. **What is the duplicate request scenario?**
   - User clicks login twice in 500ms
   - Network retries signup request 3 times
   - Load balancer forwards same request to two app instances

   For each scenario: What happens?
   - If all 100 reach database: which one succeeds?
   - If all reach token generation: how many tokens issued?
   - If all write event: how many events published?

   If you cannot answer these, go to Phase 1 and re-map the flow.

2. **What is your concurrency protection?**
   - Database unique constraint (email)
   - Optimistic lock (@Version)
   - Pessimistic lock (SELECT ... FOR UPDATE)
   - Distributed lock (Redis)
   - Idempotency key (dedup cache)
   - Transactional write (atomic, all-or-nothing)

   If you answer "I assume it won't happen", your design will fail in production.

### Phase 3 - Identify External Dependency Failure (Before Code)

For every external system your code calls:

1. **Define failure behavior: What if it times out?**
   - gRPC KMS timeout: Fail request? Return degraded response? Fail closed?
   - Kafka send failure: Retry? Use outbox? Fail transaction?
   - Redis unavailable: Fallback to database? Fail?
2. **Define failure behavior: What if it partially succeeds?**
   - Database commits, Kafka fails: Is data inconsistent?
   - Kafka succeeds, database fails: Is event orphaned?
3. **For each dependency, choose ONE:**
   - Retry with exponential backoff (bounded, max 3 attempts)
   - Fail immediately
   - Fallback to degraded mode
   - Outbox pattern for guaranteed publish

   If you say "I don't know", you are not ready to code.

### Phase 4 - Choose Implementation Pattern (Code Time)

Based on Phases 1-3, which template applies?

1. **If state is uniquely sensitive (login, signup, payment):**
   - Use distributed login lock (combat template 1)
   - Use duplicate key exception handler (combat template 6)
   - Use transactional event listener (combat template 5)

2. **If duplicate requests are expected (OTP, resend):**
   - Use dedup cache (combat template 2)

3. **If token/session state is critical:**
   - Use token revocation pattern (combat template 3)

4. **If observability is essential:**
   - Use MDC trace logging filter (combat template 4)

5. **If external events must not be lost:**
   - Use outbox pattern (section 10.2)

6. **If retries are safe:**
   - Use @Retryable or circuit breaker (section 10.2)

Copy the template. Do not invent.

### Phase 5 - Define Validation Plan (Before Merge)

Every code change must be verified against phases 1-4.

1. **Happy path test:** Feature works with valid input
2. **Duplicate request test:** Same payload sent twice; only one succeeds
   - Example: Submit signup twice rapidly; only one user created
3. **Concurrent request test:** Same request from two sources simultaneously
   - Example: Two login attempts in parallel; only one token issued
4. **Dependency failure test:** Each external system fails; behavior is defined
   - Example: Kafka timeout during login; login fails or degrades as designed
5. **Transaction rollback test:** Exception after write; state is consistent
   - Example: Database write succeeds, then code throws exception; rollback cleans up
6. **Observability test:** All actions appear in logs with traceId
   - Example: Trace single login through controller → service → repository → Kafka

If any test fails, do not merge.

### Phase 6 - Define Forensic Observability (Before Merge)

Before shipping, ask: If production breaks, can I trace what happened?

1. **Can I see the full request flow?**
   - Controller entry log with traceId ✓
   - Service action log with business context ✓
   - Database state at key points ✓
   - External call logs with timing ✓
   - Response return log ✓
2. **Can I query production state?**
   - SELECT user WHERE email=? (identify account state)
   - SELECT token WHERE user_id=? (verify token state)
   - SELECT outbox WHERE status='PENDING' (find missing events)
   - Redis GET cache:user:? (verify cache state)
   - Kafka consumer lag (verify processing)
3. **If something goes wrong, can I trace it?**
   - Grep logs by traceId to see full request path ✓
   - Query database to see what state was written ✓
   - Check Kafka broker to verify events ✓
   - Check Redis to verify cache ✓

   If you cannot trace it, add more observability before shipping.

### Phase 7 - Review Against Doctrines (Before Merge)

Before code review, self-check:

1. **Correctness state ownership:** Who controls correctness?
   - [ ] Database constraint exists (not pre-check)
   - [ ] Version field or unique key guards against race
   - [ ] Duplicate key exception is handled as business failure
2. **Concurrency first:** Does design handle 100 concurrent identical requests?
   - [ ] Duplicate requests result in one outcome (idempotent)
   - [ ] Concurrent requests do not cause data corruption
   - [ ] Lock or constraint prevents invalid states
3. **External dependency distrust:** Every external call has failure handling?
   - [ ] gRPC has timeout + retry or fallback
   - [ ] Kafka publish has outbox or retry
   - [ ] Redis miss falls back to database
4. **Evidence-based debugging:** Can production be traced?
   - [ ] traceId in all logs
   - [ ] Database state queryable
   - [ ] Metrics show health
5. **Observability through flow:** Is business ownership clear?
   - [ ] Code shows what the feature does
   - [ ] No abstraction hides the flow
   - [ ] Logs tell the story of what happened

If you check all 5, submit for review. If not, return to earlier phases.

### Execution Loop Summary

```
BEFORE CODE:
  ├─ Phase 1: Map business flow end-to-end
  ├─ Phase 2: Define duplicate & concurrent behavior
  ├─ Phase 3: Define external failure behavior
  └─ Phase 4: Choose implementation template

AT CODE TIME:
  └─ Copy template; do not invent

BEFORE MERGE:
  ├─ Phase 5: Verify all 6 test scenarios pass
  ├─ Phase 6: Verify production traceability
  ├─ Phase 7: Self-check against 5 doctrines
  └─ Submit for review
```

Every backend task runs through this loop. Every. Single. One.

If you skip a phase, production will find your mistake.

## 14.6 System Design Macro Architecture - Beyond Single Service

This handbook focuses on service-level excellence. But senior engineers must understand where the service fits in the larger system.

### API Gateway Layer

**Your role as service developer:** Understand that the API Gateway is NOT your code, but it shapes your contract.

- Gateway rate-limits per user/IP before requests reach your service.
- Gateway adds latency (typically 10-50ms); design your service assuming client sees this delay.
- Gateway may retry requests on 503/timeout; your service must handle duplicate requests (Doctrine 2).
- Gateway may terminate connections before service responds; design timeouts conservatively.

**Design implication:** Your endpoint timeout should be shorter than gateway timeout, so gateway re-routes before your transaction gets stuck.

### Service Decomposition Boundary

**Your role as service developer:** Know why THIS service is separate from others.

Vina User Service owns:

- User identity and lifecycle
- Authentication (login, OTP, device binding)
- Token lifecycle and revocation
- Password and payment method management
- Terms and compliance tracking

What it does NOT own:

- Membership data (belongs to Membership Service)
- App configuration (belongs to App Config Service)
- Private user data (belongs to Private Info Service)
- KMS secrets (belongs to KMS Service)

**Design implication:** When you call another service via gRPC, you are crossing a boundary. That call can fail. Every cross-boundary call must have failure handling (Doctrine 3).

### Distributed Tracing Architecture

**Your role as service developer:** Every endpoint must propagate traceId through all layers.

Trace flow in production:

1. API Gateway receives request, generates traceId (or receives X-Trace-Id header)
2. Gateway adds X-Trace-Id header to your service request
3. Your service receives traceId, puts it in MDC
4. Your service logs all actions with traceId in logs
5. Your service passes traceId to gRPC calls (KMS, Membership, etc.)
6. Your service passes traceId to Kafka events
7. Your service returns traceId in response header

**Implementation:** The [TraceIdFilter combat template](Section 10.2) handles this. Every request must flow through it.

**Design implication:** If you cannot trace a single login from entry to exit across 5 services, your observability is incomplete (Doctrine 5).

### Rate Limiting and Quota Enforcement

**Your role as service developer:** Respect the rate limits, but do not build them into this service alone.

- API Gateway handles IP/user-level rate limiting
- Your service may handle per-resource limits (e.g., max failed logins per user)
- Your service must reject requests gracefully when limits hit, not crash

**Common implementation:** Failed login count per user

```java
@Transactional
public ResponseT<TokenResponse> login(LoginRequest req) {
    User user = findUser(req.getEmail());

    // Check failed login rate (resource-level limit)
    if (user.getFailedLoginCount() >= MAX_FAILED_ATTEMPTS) {
        if (now < user.getLockedUntil()) {
            return ResponseT.of(ReturnCode.ACCOUNT_LOCKED, null);
        }
    }

    // Verify password
    if (!passwordMatches(req.getPassword(), user)) {
        incrementFailedCount(user);  // Rate limit tracking
        return ResponseT.of(ReturnCode.INVALID_PASSWORD, null);
    }

    resetFailedCount(user);  // Success
    return ResponseT.of(ReturnCode.SUCCESS, new TokenResponse(...));
}
```

**Design implication:** Rate limit enforcement should be fast (not hit database if possible; use Redis). If you block too much or too little, users suffer or security breaks.

### Saga Pattern for Cross-Service Transactions

**When you need it:** User deletion must cascade to Membership (remove roles) and Private Info (anonymize data).

**Two patterns:**

**Choreography (event-driven):**

- User Service publishes UserDeletionRequested
- Other services listen and handle it
- Pro: Loose coupling
- Con: Hard to track failure; if Membership fails, you don't know

**Orchestration (explicit coordination):**

- User Service calls Membership Service to revoke roles
- User Service calls Private Info Service to anonymize
- Pro: Explicit, easy to trace
- Con: Tight coupling

**For Vina:** Use orchestration with explicit failure handling:

```java
@Transactional
public ResponseT<Void> deleteUser(Long userId) {
    User user = findUser(userId);

    try {
        // Call Membership to revoke roles
        membershipClient.revokeUserRoles(userId);

        // Call Private Info to anonymize
        privateInfoClient.anonymizeUserData(userId);

        // Delete from User Service
        userRepository.delete(user);

        return ResponseT.of(ReturnCode.SUCCESS, null);
    } catch (GrpcException ex) {
        log.error("Failed to delete user {} in downstream service", userId, ex);
        return ResponseT.of(ReturnCode.EXTERNAL_SERVICE_ERROR, null);
        // Transaction rolls back; user is NOT deleted
    }
}
```

**Design implication:** If you publish events for delete but downstream services fail, user is deleted but roles remain (inconsistency). Use orchestration with rollback for critical flows.

### Multi-Region Deployment Thinking

**Your role as service developer:** Know that your service may run in multiple AWS regions simultaneously.

- Active-active regions: Requests hit nearest region
- Data must be replicated with lag; handle eventual consistency (Doctrine 3)
- Local cache (Redis) exists per region; cache is NOT shared
- Distributed lock (Redis lock) cannot work across regions reliably

**Design implication:** Do not assume your lock is truly distributed across regions. If you need global mutual exclusion, use database lock, not Redis.

## 14.7 Production Infrastructure and Deployment - What Backend Dev Must Know

You are a backend developer, not DevOps. But you must understand infrastructure enough to not ship code that breaks production.

### Kubernetes and Container Orchestration Basics

**What matters to you:**

- Your service runs in Kubernetes pods (containers)
- Pod can restart at any time; do not store state in memory (use database/cache)
- Multiple pods run your service; your code must be stateless
- Readiness and liveness probes tell Kubernetes if your pod is healthy

**Your responsibility:**

```java
@RestController
@RequestMapping("/health")
public class HealthController {

    // Liveness probe: Is the app running?
    @GetMapping("/live")
    public ResponseEntity<String> liveness() {
        return ResponseEntity.ok("alive");
    }

    // Readiness probe: Can this pod handle requests?
    @GetMapping("/ready")
    public ResponseEntity<String> readiness() {
        // Check if database and Redis are reachable
        if (!canReachDatabase() || !canReachRedis()) {
            return ResponseEntity.status(503).body("not ready");
        }
        return ResponseEntity.ok("ready");
    }
}
```

### Prometheus Metrics and Monitoring

**What matters to you:**

- Prometheus scrapes metrics from your service every 15 seconds
- Metrics are time-series: (timestamp, value) pairs
- Dashboards (Grafana) visualize metrics; alerts fire when thresholds breach

**Your responsibility:**

```java
@Service
public class LoginMetrics {

    private final MeterRegistry meterRegistry;

    public void recordLoginAttempt(String outcome) {
        // Outcome: SUCCESS, INVALID_PASSWORD, ACCOUNT_LOCKED
        meterRegistry.counter(
            "login.attempts.total",
            "outcome", outcome
        ).increment();
    }

    public void recordTokenRefreshLatency(long latencyMs) {
        meterRegistry.timer("token.refresh.latency.ms")
            .record(latencyMs, TimeUnit.MILLISECONDS);
    }
}
```

**Design implication:** Metrics you expose become the basis for alerts. If you do not expose key metrics, operations cannot detect failures.

### ELK (Elasticsearch, Logstash, Kibana) Stack

**What matters to you:**

- All application logs go to Elasticsearch
- You query logs in Kibana by searching traceId, userId, error type
- Logs are the primary debugging tool in production

**Your responsibility:**

- Every log must include traceId (you do this via MDC filter)
- Use appropriate log levels (DEBUG, INFO, WARN, ERROR)
- ERROR level = something unexpected happened; someone should be paged
- WARN level = something expected but notable happened; alert if volume is high

```java
// Good logging
if (user.getStatus() != UserStatus.ACTIVE) {
    log.warn("Login attempt for inactive user {}", userId);  // Expected event
    return ResponseT.of(ReturnCode.ACCOUNT_INACTIVE, null);
}

// Bad logging
try {
    ...
} catch (Exception ex) {
    log.error("Unexpected error", ex);  // Too vague; no context
}

// Good logging
try {
    tokenService.validate(token);
} catch (TokenExpiredException ex) {
    log.warn("Token validation failed for user {}: token expired at {}",
        userId, ex.getExpiredAt());
    return ResponseT.of(ReturnCode.TOKEN_EXPIRED, null);
}
```

### CI/CD Pipeline (Jenkins/GitLab CI)

**What matters to you:**

- Your code goes through: build → test → deploy stages
- Deployments are gated: staging first, then production
- Canary deployment: 10% of traffic → 50% → 100%

**Your responsibility:**

- Tests pass before merge (run locally first)
- Code is not production-ready until all stages pass
- Monitor canary metrics for 30 minutes before full rollout

**Design implication:** If your code change requires DB migration, you must plan zero-downtime migration (add column first, backfill, then code uses new column).

### Blue-Green and Canary Deployments

**Blue-Green:** Two identical prod environments; traffic switches instantly

- Pro: Instant rollback (switch back to blue if green breaks)
- Con: Requires 2x infrastructure cost

**Canary:** 10% of traffic to new version, 90% to old version for 30 min

- Pro: Catches bugs with real traffic before full rollout
- Con: If bug is slow, you don't see it in 30 minutes

**Your responsibility:** Design changes that are backward compatible. Old version + new version must coexist:

```
Version 1: Endpoint returns { token, expiredAt }
Version 2: Endpoint returns { token, expiredAt, refreshToken }

Both versions can coexist:
- Clients reading Version 1 ignore refreshToken
- Clients reading Version 2 use refreshToken
- No breaking change

Bad:
Version 1: Endpoint returns { token }
Version 2: Endpoint returns { accessToken, refreshToken }
// Version 1 clients break when they try to read "token"
```

## 14.8 Advanced Database Performance Operations - Beyond Tuning Concepts

### Reading Execution Plans

**When you have a slow query:**

```sql
EXPLAIN ANALYZE SELECT * FROM user WHERE status = ? AND created_at > ?;
```

You get:

```
Seq Scan on user (cost=0.00..10000.00 rows=50000) (actual time=0.1..100ms)
  Filter: status = 'ACTIVE' AND created_at > ?
  Rows out: 5000
```

**Interpretation:**

- `Seq Scan`: Full table scan (bad for large table)
- `cost=0..10000`: Planner estimate (not actual time)
- `actual time=0.1..100ms`: Real time (100ms is slow for this query frequency)
- `Rows out: 5000`: Returns 5000 rows

**Fix:** Add composite index:

```sql
CREATE INDEX idx_user_status_created ON user(status, created_at);
```

After index:

```
Index Scan using idx_user_status_created (cost=0..100.00 rows=5000) (actual time=0.1..2ms)
  Index Cond: status = 'ACTIVE' AND created_at > ?
  Rows out: 5000
```

**50x faster.** This is the ROI of understanding execution plans.

### Composite Index Pathology

**Common mistake: Index order matters**

```sql
-- Index: (status, created_at, user_id)

-- Query 1: Uses index efficiently
WHERE status = 'ACTIVE' AND created_at > ?
-- Filters by first column, then second

-- Query 2: Uses index inefficiently
WHERE created_at > ? AND status = 'ACTIVE'
-- Same filters, but in different order; index cannot help with created_at filter alone
```

**Rule:** Index columns in order of: (1) equality, (2) range, (3) sort

```
Good index order: (status, created_at, user_id)
WHERE status = ? AND created_at > ? ORDER BY user_id
// All three columns are used: equality, range, sort
```

### Lock Wait Analysis

**When you see lock contention:**

```sql
-- PostgreSQL
SELECT * FROM pg_stat_activity WHERE wait_event_type = 'Lock';

-- MySQL
SHOW ENGINE INNODB STATUS;
```

This shows:

- Which transactions are waiting for locks
- Which rows are locked
- How long they've been waiting

**Root cause:** Transaction 1 locks row A, then waits for row B. Transaction 2 locks row B, then waits for row A. → Deadlock.

**Fix:** Enforce lock order or reduce transaction scope.

```
Bad:
UPDATE user SET ... WHERE id = 1;  // Lock user:1
UPDATE device SET ... WHERE user_id = 1;  // Lock device

Good:
UPDATE device SET ... WHERE user_id = 1;  // Lock device first
UPDATE user SET ... WHERE id = 1;  // Lock user second
// Same order every time → no deadlock
```

### Connection Pool Benchmarking

**Your service has Hikari connection pool (default 10, production 20-50).**

When pool is saturated:

```
2024-01-15 12:34:56 [ERROR] HikariPool: Connection not available, request timed out after 30000ms
```

**Fix:** Increase pool size. But how much?

**Formula:** pool_size = (core_count \* 2) + buffer

For 8-core server: 8 \* 2 + 4 = 20 connections

But actually measure:

```
Monitor: Connection wait time (should be < 1ms)
Monitor: Active connections (should be < 80% of max)
Monitor: Idle connections (should be > 20%)
```

If pool is always at 50% utilization max, you are over-provisioned (waste).
If pool is always at 100% utilization, you need more.

### Read Replicas and Replication Lag

**Your architecture has:**

- Primary database (accepts writes)
- Read replicas (for SELECT queries)

**Replication lag:** Changes on primary take 100-500ms to reach replicas.

**Design implication:** If you write user data, then immediately query read replica, you might get stale data.

```java
@Transactional
public void updateUser(Long userId) {
    userRepository.save(user);  // Writes to primary
}

// Later, in same request:
@Transactional(readOnly = true)
public User getUser(Long userId) {
    // If this hits read replica, you get stale data!
    return userRepository.findById(userId);
}
```

**Fix:** Read-after-write must hit primary:

```java
@Transactional
public void updateUser(Long userId) {
    userRepository.save(user);  // Primary
}

@Transactional(readOnly = true)
public User getUser(Long userId) {
    // Force primary (JPA: no standard way; use @Transactional on master datasource)
    return userRepository.findById(userId);
}
```

Or use single query:

```java
@Transactional
public User updateAndReturn(Long userId) {
    userRepository.save(user);
    return userRepository.findById(userId).get();  // Same transaction, definitely primary
}
```

## 14.9 Vina User Service Codebase Alignment - Doctrines in Real Code

This section maps the five doctrines to actual files and patterns in the Vina User Service codebase.

### Doctrine 1: Correctness State Ownership - Where to Find It

**Doctrine 1 says:** Correctness must be owned by one entity (database constraint/version).

**In Vina codebase:**

- **User entity:** `src/main/java/com/vanilacorp/vanila/user/entity/User.java`
  - `@Column(unique = true) String email` → Database enforces uniqueness (not pre-check)
  - `@Version Long version` → Optimistic lock for concurrent updates
  - `@Enumerated UserStatus status` → Single source of truth for user state

- **UserOtp entity:** `src/main/java/com/vanilacorp/vanila/user/entity/UserOtp.java`
  - `@Column(unique = true) String otpId` → Prevents duplicate OTP processing
  - `LocalDateTime expiredAt` → Single source of truth for validity

- **UX pattern to avoid:** `UserRepository.existsByEmail(email) then save(user)` ← NOT a correctness guard
- **UX pattern to use:** Catch `DataIntegrityViolationException` on duplicate email ← Correctness via constraint

**Your role:** When you modify User or UserOtp, ensure the constraint is the guard, not a pre-check.

### Doctrine 2: Concurrency First - Where to Find It

**Doctrine 2 says:** Design assuming 100 concurrent identical requests.

**In Vina codebase:**

- **LoginController:** `src/main/java/com/vanilacorp/vanila/user/controller/LoginController.java`
  - Handle concurrent login attempts for the same user
  - Use distributed login lock (cache template)

- **OtpServiceFactory:** `src/main/java/com/vanilacorp/vanila/user/otp/OtpServiceFactory.java`
  - Routes to OtpService based on channel (SMS, Zalo, Virtual)
  - Multiple concurrent OTP requests should use dedup cache

- **Pattern to avoid:** No mutual exclusion → Concurrent logins issue multiple tokens
- **Pattern to use:** Redis SETNX lock → Only one login succeeds per user

**Your role:** When you write `@Transactional` method, ask: "What if 10 identical requests hit this at the same time?"

### Doctrine 3: External Dependency Distrust - Where to Find It

**Doctrine 3 says:** Every external call can fail; define failure behavior.

**In Vina codebase:**

- **KmsClientService:** `src/main/java/com/vanilacorp/vanila/user/service/KmsClientService.java`
  - gRPC call to KMS for encryption/decryption
  - Must have timeout + retry or fallback

- **Configuration:** `src/main/resources/application.yml`
  - gRPC deadline: `grpc.deadline.seconds = 3`
  - Kafka timeout: `kafka.request.timeout.ms = 30000`

- **LoginServiceImpl:** `src/main/java/com/vanilacorp/vanila/user/service/impl/LoginServiceImpl.java`
  - If KMS fails, what happens? (fail-closed, not fail-open)
  - If Kafka fails, what happens? (outbox pattern or rollback)

- **Pattern to avoid:** Fire-and-forget Kafka publish → Lost events
- **Pattern to use:** Outbox table + publisher job → Guaranteed publish

**Your role:** Before shipping a feature, trace every external call and ensure failure is handled.

### Doctrine 4: Evidence-Based Debugging - Where to Find It

**Doctrine 4 says:** Never guess; trace evidence hop by hop.

**In Vina codebase:**

- **TraceIdFilter:** `src/main/java/com/vanilacorp/vanila/user/filter/TraceIdFilter.java`
  - Adds X-Trace-Id to every request
  - All logs include traceId in MDC

- **LoginController logging:**

  ```java
  @PostMapping("/login")
  public ResponseEntity<ResponseT<LoginResponse>> login(@RequestBody LoginRequest req) {
      log.info("[{}] Login attempt for user {}", MDC.get("traceId"), req.getEmail());
      ...
      log.info("[{}] Login successful, token issued", MDC.get("traceId"));
  }
  ```

- **Production investigation:** `grep "traceId-12345" logs/* | sort` → See full request flow

- **Pattern to avoid:** `log.error("Error occurred")` → No context, no traceability
- **Pattern to use:** `log.error("[{}] Error during login for user {}: {}", traceId, userId, ex.getMessage())` → Fully traceable

**Your role:** When you write a method that does work, add a log line at entry and exit with traceId. Future you or ops team will thank you.

### Doctrine 5: Observability Through Business Flow Ownership - Where to Find It

**Doctrine 5 says:** Every action must be observable; code must show its purpose.

**In Vina codebase:**

- **UserServiceImpl:** `src/main/java/com/vanilacorp/vanila/user/service/impl/UserServiceImpl.java`
  - Business flow is readable from method structure
  - Flow ownership is clear (service, not abstract layer)

- **UserController:** `src/main/java/com/vanilacorp/vanila/user/controller/UserController.java`
  - Thin controller, delegates to service
  - Request/response flow is easy to trace

- **OtpServiceFactory:** `src/main/java/com/vanilacorp/vanila/user/otp/OtpServiceFactory.java`
  - Strategy selection is explicit
  - Caller knows which OTP service is being used

- **Pattern to avoid:** Deep abstraction → `service.process()` → Where does the flow actually go?
- **Pattern to use:** Clear method names → `loginUser()`, `verifyOtp()`, `revokeToken()` → Flow is obvious

**Your role:** When you write code, ensure that someone reading `UserController.login()` can see the entire flow without diving into 5 levels of abstraction.

### Code Reading Assignments

To understand the doctrines through real code:

1. **Read LoginServiceImpl end-to-end** (Doctrine 1: state ownership, 2: concurrency)
   - Understand how user state transitions (ACTIVE → LOCKED → ACTIVE)
   - See how concurrent login attempts are handled

2. **Read OtpServiceFactory and AbstractOtpService** (Doctrine 2: concurrency, 3: dependency handling)
   - See factory pattern for strategy selection
   - See how each OTP channel handles failure

3. **Read UserRepository and User entity** (Doctrine 1: correctness, 4: query observability)
   - Understand index design and query performance
   - See how constraints enforce correctness

4. **Read any @Transactional method** (Doctrine 1, 2, 3: all together)
   - See transaction boundaries
   - See how state is managed
   - See external calls and their failure handling

5. **Read TraceIdFilter and any controller** (Doctrine 4 & 5: observability)
   - See how traceId flows through system
   - See how logs tell the story

If you cannot trace a single request from entry to exit through the real codebase, reading this handbook has not made you a senior yet. The doctrines must become muscle memory through real code, real bugs, and real production incidents.

## 15. Final Rule

If the code only works in the happy path, it is not production-ready.

Before shipping a backend change, verify:

- duplicate request handling (**Doctrine 1:** correctness state ownership)
- concurrent request safety (**Doctrine 2:** concurrency first)
- slow downstream behavior (**Doctrine 3:** external dependency distrust)
- database lock behavior (**Doctrine 1:** correctness state)
- Kafka or Redis outage behavior (**Doctrine 3:** dependency failure)
- production debugging via logs and tracing (**Doctrine 4 & 5:** evidence-based, observability)

That is the difference between basic CRUD skill and senior backend skill.

Every section of this handbook reinforces one or more of the five core doctrines. Return to them when in doubt.

---

**END OF OPERATING MANUAL - COMPLETE DOCTRINE**

This handbook now provides:

1. ✅ **Five Core Doctrines** - the backbone that never changes (Section 0.5)
2. ✅ **How to think** - Problem Solving Playbook tied to doctrines (Section 2)
3. ✅ **How to implement** - 11 templates + 6 auth combat templates (Section 10.2)
4. ✅ **How to simulate failures** - 6 incident scenario drills (Section 10.3)
5. ✅ **Why internals behave** - Spring/Hibernate/Redis/Kafka/Tomcat mechanics (Section 10.5)
6. ✅ **How to investigate** - 5 forensic reasoning trees with if-then logic (Section 12.1)
7. ✅ **How to spot risk** - 12 code smells + red flag review map (Section 10.1.1)
8. ✅ **How to decide** - Decision matrix + 10 commandments (Sections 13.1, 14)
9. ✅ **The Mandatory Execution Loop** - 7 phases every task must follow (Section 14.5)

This is now a **commanding doctrine** - not just information, but a system that teaches, enforces, and guides.

Use this as your operating system for production backend work.

---

**END OF OPERATING MANUAL - COMPLETE PROFESSIONAL HANDBOOK**

This handbook has been structured in 9 competency tiers:

**Core Foundation:**

1. ✅ **Five Core Doctrines** - The immutable backbone (Section 0.5)
2. ✅ **How to think** - Problem Solving Playbook operationalizing all doctrines (Section 2)

**Service-Level Excellence:** 3. ✅ **How to implement** - 17 production templates (11 core + 6 auth-specific) (Section 10.2) 4. ✅ **How to simulate failures** - 6 incident drills for production reflex (Section 10.3) 5. ✅ **Why internals behave** - Spring/Hibernate/Redis/Kafka/Tomcat mechanics (Section 10.5) 6. ✅ **How to investigate** - 5 forensic reasoning trees with evidence interpretation (Section 12.1) 7. ✅ **How to spot risk** - 12 code smells + red flag review map (Section 10.1.1) 8. ✅ **How to decide** - Decision matrix + 10 commandments (Sections 13.1 & 14)

**Execution and Validation:** 9. ✅ **Mandatory Execution Loop** - 7-phase mandatory process for every task (Section 14.5)

**Macro Context (Beyond Service):** 10. ✅ **System Design Macro Architecture** - API Gateway, service decomposition, sagas, tracing, multi-region (Section 14.6) 11. ✅ **Production Infrastructure and Deployment** - Kubernetes, Prometheus, ELK, CI/CD, canary/blue-green (Section 14.7) 12. ✅ **Advanced Database Performance Operations** - Execution plans, composite indexes, lock analysis, replication (Section 14.8)

**Real Codebase Alignment:** 13. ✅ **Vina Codebase Alignment** - All doctrines mapped to actual files and code patterns (Section 14.9)

---

This handbook is now:

- **Commanding** - Not just reference; a doctrine system that teaches, enforces, and guides
- **Complete** - Covers service-level production engineering end-to-end
- **Contextual** - Understands where this service fits in the larger system
- **Infrastructure-aware** - Knows what the backend dev must understand about ops
- **Performance-driven** - From conceptual to execution plan reading
- **Codebase-grounded** - Mapped to actual Vina User Service patterns

**Next Steps:**

To turn theory into production muscle memory:

1. **Read the Five Core Doctrines** (Section 0.5) until you can recite them from memory
2. **Study one combat template per day** (Section 10.2) and understand its production risk
3. **Apply the Mandatory Execution Loop** (Section 14.5) to your next 5 tasks
4. **Read the real Vina codebase** using Section 14.9 as your guide
5. **Debug one production incident** using the forensic reasoning trees (Section 12.1)
6. **Contribute one performance optimization** using Section 14.8 as your reference

Use this as your authoritative reference for production backend work in Vina User Service.
