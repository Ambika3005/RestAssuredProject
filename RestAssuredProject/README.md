# REST API Automation Framework (Rest Assured + TestNG)

A layered API test framework for the [reqres.in](https://reqres.in) demo API, built with
**Java 17, Rest Assured 7, TestNG 7, Jackson and Maven**. The framework code lives in
`src/test/java/com/api`. The older practice classes (`tests.*`, `SoapXMLRequest`) are kept
as they were.

---

## 1. Why build a framework at all?

A single test can be written in five lines of `given().when().then()`. The trouble starts
at test number 50:

| Problem without a framework | How the framework solves it |
|---|---|
| Base URL, headers and auth copied into every test | Defined once in `SpecFactory` and the config files |
| Switching QA → staging means editing code | `-Denv=staging` picks another properties file |
| JSON bodies written as strings, so typos are found only at runtime | POJOs in `models`, converted by Jackson |
| Endpoint paths scattered across tests | All paths in `Routes`, all calls in `UserApi` |
| Test data hard-coded, so tests clash with each other | `TestDataFactory` (random data) and `DataProviders` (JSON files) |
| Network blips fail the build | `RetryAnalyzer` re-runs a test, `RateLimitHandler` waits out 429s |
| No idea what ran, how long it took or why it failed | `TestListener` logs every test; Rest Assured logs failed calls |
| One huge run for every purpose | TestNG groups and suites: `smoke`, `regression`, `contract`, `negative` |

The idea is **separation of concerns**: each layer has one job, so a change in the API, the
environment or the data touches one place instead of every test.

---

## 2. Architecture

```
            testng.xml / testng-smoke.xml   (which tests, which listeners)
                           |
   +-----------------------v------------------------+
   |  tests      UserCrudTests, UserContractTests,  |  WHAT to check
   |             UserDataDrivenTests                |  (scenarios + assertions)
   +----------------------+-------------------------+
            extends       |  uses
   +----------------------v-------------------------+
   |  base       BaseTest                           |  shared setup
   +----------------------+-------------------------+
   |  endpoints  UserApi, Routes                    |  HOW to call the API
   |  utils      RateLimitHandler                   |
   +----------------------+-------------------------+
   |  specs      SpecFactory                        |  common request/response rules
   +----------------------+-------------------------+
   |  config     ConfigManager, FrameworkConstants  |  WHERE (environment settings)
   +------------------------------------------------+
   models (POJOs)   data (test data)   listeners (logging, retry)  <- used across layers
```

**A test's life:** `testng.xml` starts TestNG → listeners are registered → `BaseTest` sets up
logging and creates `UserApi` → the test builds data (`TestDataFactory` or `DataProviders`)
→ calls `userApi.createUser(...)` → `UserApi` builds the request from `SpecFactory` (which
reads `ConfigManager`) and sends it through `RateLimitHandler` → the test checks the
`Response` against a `ResponseSpecification` and converts the body to a POJO for
assertions → `TestListener` logs PASS/FAIL, and `RetryAnalyzer` decides whether to re-run.

---

## 3. Folder structure

```
RestAssuredProject/
├── pom.xml                      dependencies, Surefire (runs the suite), Allure plugin
├── testng.xml                   regression suite (group "regression")
├── testng-smoke.xml             smoke suite (group "smoke")
└── src/test/
    ├── java/com/api/
    │   ├── config/      ConfigManager, FrameworkConstants
    │   ├── specs/       SpecFactory
    │   ├── base/        BaseTest
    │   ├── endpoints/   Routes, UserApi
    │   ├── models/      UserRequest, UserResponse, UserData, SingleUserResponse, UserListResponse
    │   ├── data/        TestDataFactory, DataProviders
    │   ├── utils/       RateLimitHandler
    │   ├── listeners/   TestListener, RetryAnalyzer, RetryTransformer
    │   └── tests/       UserCrudTests, UserContractTests, UserDataDrivenTests
    └── resources/
        ├── allure.properties   where Allure writes results (target/allure-results)
        ├── config/      qa.properties, staging.properties
        ├── schemas/     single-user-schema.json, users-list-schema.json, user-response-schema.json
        └── testdata/    users.json
```

---

## 4. Every class, and why it exists

### config: *where* the tests run

**`ConfigManager`** reads `config/{env}.properties` from the classpath. `env` comes from
`-Denv` and defaults to `qa`.
- **Why:** environment details (URL, keys, timeouts) must never be hard-coded. One switch
  (`-Denv=staging`) moves the whole suite to another environment.
- **How:** a `-D` system property with the same name overrides any key, so CI can inject
  secrets such as `-Dapi.key=...` without committing them.
- **Fails fast:** a missing key throws a clear error at startup instead of a confusing
  NullPointerException later.
- **Pattern:** the properties load once in a `static final` field (a simple Singleton),
  and the private constructor means nobody can create instances.

**`FrameworkConstants`** holds values that never change between environments: folder names,
header names and TestNG group names.
- **Why:** group names used in `@Test(groups = SMOKE)` must match `testng.xml`, so a constant
  means a typo is a compile error, not a test that silently never runs.

### specs: rules shared by every request and response

**`SpecFactory`**
- **`requestSpec()`** sets the base URI and path, JSON content type, `User-Agent`, the optional
  `x-api-key`, request logging, and the `AllureRestAssured` filter that attaches every request
  and response to the Allure report. **`responseSpec(status)`** expects a status code and a
  response time under the budget. **`jsonResponseSpec(status)`** adds the JSON content type.
- **Why:** Rest Assured's `RequestSpecification` and `ResponseSpecification` remove
  duplication. If the API adds an auth header tomorrow, you change one line here, not 200
  tests. The response-time check gives every test a basic performance guard for free.
- **Pattern:** Factory (and Rest Assured's Builder underneath).

### base: shared setup

**`BaseTest`** is the abstract parent of every test class.
- `@BeforeSuite` turns on Rest Assured's *log-only-on-failure* mode and prints the
  environment banner.
- `@BeforeClass` creates the `UserApi` client.
- **Why:** tests contain only their scenario. Setup lives in one place, and inheritance gives
  every test the same logger and clients.

### endpoints: *how* the API is called

**`Routes`** lists every endpoint path (`/users`, `/users/{id}`).
- **Why:** if the API renames a path, one file changes.

**`UserApi`** has one method per operation: `getUser`, `listUsers`, `createUser`,
`updateUser`, `patchUser`, `deleteUser`.
- **Why:** this is the **Service Object Model**, the API version of Page Object Model. Tests say
  *what* they do (`userApi.createUser(user)`), not *how*. HTTP details stay out of tests.
- **Returns the raw `Response`:** each test chooses its own assertions, and negative tests
  (404, 400) can use the same client.
- **Rate limits:** every call goes through `RateLimitHandler`.

### models: typed request and response bodies (POJOs)

| Class | Represents |
|---|---|
| `UserRequest` | body sent to POST/PUT/PATCH: `{"name","job"}`, with a **Builder** |
| `UserResponse` | body returned by POST/PUT/PATCH: `id`, `name`, `job`, `createdAt`, `updatedAt` |
| `UserData` | one user: `id`, `email`, `first_name`, `last_name`, `avatar` |
| `SingleUserResponse` | `GET /users/{id}`: `{"data": UserData}` |
| `UserListResponse` | `GET /users?page=N`: paging fields plus `List<UserData>` |

**Why POJOs instead of JSON strings or `JSONObject`:**
- **Serialization:** Rest Assured hands the POJO to Jackson, which turns it into JSON.
- **Deserialization:** `response.as(UserResponse.class)` turns JSON back into a typed object,
  so assertions read like `created.getName()`, and the compiler catches typos.
- **`@JsonProperty("first_name")`:** maps the API's snake_case to Java's camelCase.
- **`@JsonIgnoreProperties(ignoreUnknown = true)`:** tests don't break when the API adds fields
  such as reqres's `support` and `_meta`.
- **`@JsonInclude(NON_NULL)` on `UserRequest`:** unset fields are left out, which is exactly
  what a PATCH (partial update) needs.
- **Builder pattern:** `UserRequest.builder().name("A").job("B").build()` reads clearly and
  scales to bodies with many optional fields.

### data: test data kept apart from test logic

**`TestDataFactory`** creates fresh random data, for example `randomUser()` gives
`"Lindsay-4821"` / `"SDET"`.
- **Why:** unique data means tests are independent and repeatable, and can run in parallel
  without colliding. Datafaker / Java Faker do the same with realistic values.

**`DataProviders`** provides a TestNG `@DataProvider` that reads `testdata/users.json` with
Jackson.
- **Why:** this is **data-driven testing**. One test method runs once per JSON entry, and
  adding a case means editing a data file, not Java.

### utils: cross-cutting helpers

**`RateLimitHandler`** handles `429 Too Many Requests`.
- **Short limit:** when the server sends `Retry-After` or `RateLimit-Reset`, it waits that long
  and resends.
- **Daily quota used up:** when `X-RateLimit-Remaining` is 0 with no short wait, it logs why
  once and throws TestNG's `SkipException`. It remembers this for the rest of the run, so every
  later API test is reported as **SKIPPED** (blocked by the environment, not a product bug)
  without sending another request.
- **Why:** shared and third-party APIs throttle clients. Handling it in the client layer
  keeps tests clean and the suite stable.

### listeners: TestNG hooks, registered in `testng.xml`

**`TestListener`** (`ITestListener`) logs START / PASS / FAIL / SKIP with durations and
parameters, plus a summary.
- **Why:** you can see at a glance what ran and why it failed. This is also where you plug in
  a report (ExtentReports / Allure) or attach request and response logs.

**`RetryAnalyzer`** (`IRetryAnalyzer`) re-runs a failed test up to `retry.count` times.
- **Why:** it absorbs occasional network flakiness. Keep the count low (1–2), because retries
  can hide real problems.
- It never retries a skipped test or a run whose API quota is used up, because that retry is
  certain to fail and only spends another request.

**`RetryTransformer`** (`IAnnotationTransformer`) attaches `RetryAnalyzer` to *every* `@Test`
automatically.
- **Why:** without it, every test would need `@Test(retryAnalyzer = ...)`.

### tests: *what* is checked

**`UserCrudTests`** holds functional tests for GET one, GET list, POST, PUT, PATCH and
DELETE, plus a negative 404. Each follows **Arrange / Act / Assert**.

**`UserContractTests`** holds **contract (schema) tests**: responses are validated against
JSON Schemas in `resources/schemas`.
- **Why:** they catch *structural* breaking changes (a field removed, renamed or with a new
  type) that value checks can miss.

**`UserDataDrivenTests`** runs the same POST scenario for every row in `users.json`.

**Groups:** `smoke` (critical, fast), `regression` (everything), `contract`, `negative`.

---

## 5. How to run

| Where | Command / action |
|---|---|
| Eclipse | Right-click `testng.xml` → **Run As → TestNG Suite** (or `testng-smoke.xml`) |
| Eclipse, one class | Right-click a test class → **Run As → TestNG Test** |
| Maven, regression | `mvn test` |
| Maven, smoke | `mvn test -Dsuite=testng-smoke.xml` |
| Another environment | `mvn test -Denv=staging` |
| Override one setting | `mvn test -Dlog.all=true -Dretry.count=0` |

Reports: TestNG writes HTML reports to `test-output/` (Eclipse) or
`target/surefire-reports/` (Maven).

### Allure report

`allure-testng` records every test into `target/allure-results/` (set in
`src/test/resources/allure.properties`), whether you run from Maven or Eclipse.
`AllureRestAssured` adds each HTTP request and response as an attachment.

| Step | Command |
|---|---|
| 1. Run the tests | `mvn clean test` (or run `testng.xml` in Eclipse) |
| 2. Build the report | `mvn allure:report` |
| 3. Open it | double-click `target/site/allure-maven-plugin/index.html` |
| Or build and open in one go | `mvn allure:serve` |

- The report is one self-contained `index.html` (`singleFile` in `pom.xml`), so it opens from
  disk and can be emailed or archived by CI.
- The first `allure:report` downloads Node.js and Allure 3 into `.allure/` (git-ignored),
  so it is slower. Later runs reuse them.
- If some tests fail, `mvn test` stops the build. Run `mvn allure:report` as a separate
  command afterwards: it still builds the report from the results.
- `mvn clean` deletes `target/`, so old results never mix with new ones.

> **reqres.in limits:** anonymous scripted clients get about 40 requests a day per IP
> (20 per minute). A full regression run uses about 15. If you see
> *"rate_limit_exceeded"*, either wait for the daily reset (midnight UTC) or create a free
> account at reqres.in and paste its key into `src/test/resources/config/secrets.properties`
> (`api.key=...`). That file is git-ignored, so the key never reaches GitHub; a committed
> `secrets.properties.example` shows the format. On CI, pass `-Dapi.key=...` instead.

---

## 6. Design patterns and principles used

| Pattern / principle | Where |
|---|---|
| Service Object Model (API Page Object) | `UserApi` |
| Builder | `UserRequest.Builder`, Rest Assured spec builders |
| Factory | `SpecFactory`, `TestDataFactory` |
| Singleton (config loaded once) | `ConfigManager` |
| Inheritance / template setup | `BaseTest` |
| Data-driven testing | `DataProviders` + `users.json` |
| Separation of concerns, DRY | each package has one job; nothing is defined twice |
| Fail fast | `ConfigManager` missing-key errors, `RateLimitHandler` quota stop |

---

## 7. Interview questions this framework answers

**Walk me through your framework.** Use section 2: layers from config up to tests, then
the life of one test.

**How do you handle multiple environments?** `ConfigManager` + `config/{env}.properties`,
chosen with `-Denv`, with any key overridable by `-D`. Secrets come from CI variables, not
from Git.

**Why POJOs? What are serialization and deserialization?** Java object ↔ JSON through
Jackson: `.body(pojo)` and `response.as(Pojo.class)`. You get type safety and readable
assertions, and `ignoreUnknown` handles extra fields.

**RequestSpecification vs. ResponseSpecification?** One holds shared *input* (URI, headers,
auth, logging); the other holds shared *expectations* (status, content type, response time).

**How do you validate a response?**
- Status code and response time (through the spec)
- Field values (POJO plus TestNG/Hamcrest assertions)
- Structure (JSON Schema)
- Negative cases (404)

**How do you do data-driven testing?** `@DataProvider` reading external JSON. The same idea
works with Excel (Apache POI) or CSV.

**How do you handle flaky tests?** First find the cause. For genuine network noise:
`RetryAnalyzer` via `IAnnotationTransformer`, a low retry count, and `RateLimitHandler`
for 429s.

**What TestNG features do you use?** Groups, suites, `@DataProvider`, `@BeforeSuite` /
`@BeforeClass`, listeners (`ITestListener`, `IRetryAnalyzer`, `IAnnotationTransformer`) and
`description`.

**How would you run it in CI?** `mvn test -Denv=qa -Dsuite=testng-smoke.xml` on every pull
request and the full regression nightly, with Jenkins / GitHub Actions running
`mvn allure:report` and publishing the Allure report (Jenkins also has an Allure plugin).

**How would you add authentication?** Fetch a token once in `@BeforeSuite`, or in a
`TokenManager` that caches it until expiry, and add it in `SpecFactory.requestSpec()` with
`.addHeader("Authorization", "Bearer " + token)`, or use `.auth().oauth2(token)`.

**How would you run tests in parallel?** `parallel="classes" thread-count="4"` in
`testng.xml`. The framework is ready because it doesn't change Rest Assured's shared global
settings per test, specs are built per call, and test data is unique. If state must be shared
per thread, use `ThreadLocal`.

## 8. Ideas for extending it

- **Richer Allure reports:** `@Epic`, `@Feature`, `@Severity` and `@Step` annotations, and
  an `environment.properties` file in `allure-results` showing env and base URI
- **More resources:** add `Routes` entries, an `XxxApi` client, POJOs and tests, following
  the same layers
- **Auth:** a `TokenManager` and an auth header in `SpecFactory`
- **Logging to file:** a Rest Assured `RequestLoggingFilter` / `ResponseLoggingFilter` writing
  to a `PrintStream`, attached to the report
- **Database checks:** a `DbUtils` class (JDBC) to verify that an API call really changed the
  data
- **Contract testing with Pact:** consumer-driven contracts between services
