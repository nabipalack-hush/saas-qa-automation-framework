# SaaS QA Automation Framework

A production-grade, senior-level QA automation framework covering **API testing**, **UI testing**, **performance/load testing**, and **CI/CD pipeline integration** — built for enterprise SaaS applications.

[![CI](https://github.com/nabipalack-hush/saas-qa-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/nabipalack-hush/saas-qa-automation-framework/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-11-orange)](https://openjdk.org/)
[![Selenium](https://img.shields.io/badge/Selenium-4.18-green)](https://selenium.dev)
[![REST Assured](https://img.shields.io/badge/REST_Assured-5.4-blue)](https://rest-assured.io)

---

## Architecture

```
saas-qa-automation-framework/
├── .github/workflows/ci.yml        ← GitHub Actions CI/CD (API + UI + nightly regression)
├── src/test/java/com/qa/
│   ├── api/                        ← REST Assured API test suites
│   │   └── UserApiTest.java        ← CRUD + error handling + pagination
│   ├── ui/
│   │   ├── pages/                  ← Page Object Model
│   │   │   ├── BasePage.java       ← ThreadLocal driver, waits, shared actions
│   │   │   ├── LoginPage.java      ← Login page locators + fluent methods
│   │   │   └── DashboardPage.java  ← Dashboard interactions
│   │   └── tests/
│   │       ├── BaseUITest.java     ← Setup/teardown + auto screenshot on failure
│   │       └── LoginTest.java      ← Smoke + regression login scenarios
│   └── utils/
│       ├── ApiClient.java          ← REST Assured wrapper (Allure-integrated)
│       └── DriverManager.java      ← ThreadLocal WebDriver factory (parallel-safe)
├── src/main/java/com/qa/config/
│   └── ConfigManager.java          ← Environment-aware config (qa/staging/prod)
├── docker/
│   ├── Dockerfile                  ← Containerised test runner
│   └── docker-compose.yml          ← Selenium Grid (Chrome + Firefox nodes)
├── jmeter/
│   └── saas-load-test.jmx          ← JMeter load/stress/endurance test plan
└── pom.xml                         ← Maven build + Allure reporting
```

---

## Tech Stack

| Layer | Tools |
|-------|-------|
| **Language** | Java 11 |
| **UI Automation** | Selenium WebDriver 4, Page Object Model, Page Factory |
| **API Testing** | REST Assured 5, JSON Schema Validator |
| **BDD** | Cucumber 7, Gherkin |
| **Test Runner** | TestNG (parallel, grouped, parameterized) |
| **Performance** | Apache JMeter (baseline, stress, endurance) |
| **Reporting** | Allure Reports (auto-published to GitHub Pages) |
| **Logging** | Log4j 2 |
| **Assertions** | AssertJ (soft assertions) |
| **CI/CD** | GitHub Actions (push, PR, nightly cron) |
| **Containerization** | Docker, Docker Compose + Selenium Grid |
| **Build** | Maven |

---

## Design Patterns

### ThreadLocal WebDriver — True Parallel Execution
```java
// Each test thread gets its own browser — no shared state, no flaky cross-thread failures
private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
```

### Environment-Aware Config
```bash
# Run against different environments without code changes
mvn test -Dsuite=testng-api.xml -Denv=staging
mvn test -Dsuite=testng-api.xml -Denv=production
```

### Fluent Page Objects
```java
// Readable, chainable test steps
new LoginPage()
    .open()
    .login("user@example.com", "password")
    .clickLogin()
    .isLoaded();
```

### Soft Assertions — Collect All Failures
```java
// Don't stop at the first failure — capture everything in one run
SoftAssertions soft = new SoftAssertions();
soft.assertThat(response.statusCode()).isEqualTo(200);
soft.assertThat(response.jsonPath().getString("id")).isNotBlank();
soft.assertAll(); // reports all failures together
```

---

## Running Tests

### Prerequisites
- Java 11+
- Maven 3.8+
- Chrome (for UI tests)

### API Tests
```bash
mvn clean test -Dsuite=testng-api.xml
```

### UI Smoke Tests
```bash
mvn clean test -Dsuite=testng-ui-smoke.xml -Dheadless=true
```

### Full Regression
```bash
mvn clean test -Dsuite=testng-parallel.xml -Denv=qa
```

### Docker (Selenium Grid — no local browser needed)
```bash
cd docker
docker-compose up --abort-on-container-exit
```

### JMeter Load Test
```bash
jmeter -n -t jmeter/saas-load-test.jmx \
  -JTHREADS=100 -JRAMPUP=60 -JDURATION=300 \
  -l results.jtl -e -o jmeter-report/
```

---

## CI/CD Pipeline

GitHub Actions runs on every push and pull request:

| Job | Trigger | What it does |
|-----|---------|--------------|
| `api-tests` | push/PR | Runs all REST Assured API tests |
| `ui-tests` | push/PR | Runs UI smoke suite in headless Chrome |
| `allure-report` | after both | Publishes Allure report to GitHub Pages |
| Nightly regression | 2am UTC daily | Full suite against QA environment |

Failure screenshots are automatically uploaded as CI artifacts.

---

## API Test Coverage

| Endpoint | Methods | Assertions |
|----------|---------|-----------|
| `/users` | GET (list + pagination) | status, page, data not empty |
| `/users/{id}` | GET, PUT, PATCH, DELETE | status, field values, 404 handling |
| `/users` | POST | 201, id generated, createdAt present |

---

## Performance Test Scenarios

| Scenario | Users | Ramp-up | Duration | SLA |
|----------|-------|---------|----------|-----|
| Baseline | 50 | 30s | 2 min | < 2s response |
| Stress | 200 | 60s | 5 min | < 5s response |
| Endurance | 50 | 30s | 30 min | No memory leaks |
