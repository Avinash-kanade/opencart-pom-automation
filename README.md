# OpenCart 4.x Demo Automation Suite (POM Framework)

Production-ready **Page Object Model (POM)** UI test automation framework built with **Java 22**, **Selenium WebDriver 4.55.0**, **TestNG 7.13.0**, **Maven**, **ExtentReports 5.1.2**, and **Log4j2 2.26.1**.

## Architecture & Folder Structure

```text
OpenCart/
├── pom.xml                                        # Maven dependencies & Surefire/Compiler plugins (JDK 22)
├── testng.xml                                     # Master TestNG suite (Demo Smoke + Store Front + Admin)
└── src/
    ├── main/
    │   ├── java/com/opencart/automation/
    │   │   ├── config/ConfigManager.java          # System property -> env var -> config.properties loader
    │   │   ├── driver/
    │   │   │   ├── BrowserType.java               # CHROME, FIREFOX, EDGE
    │   │   │   └── DriverFactory.java             # ThreadLocal WebDriver, headless & cross-browser setup
    │   │   ├── exceptions/
    │   │   │   └── BotChallengeDetectedException.java
    │   │   ├── listeners/
    │   │   │   ├── ExtentTestListener.java        # ExtentReports + failure/skip screenshots + Log4j2
    │   │   │   ├── RetryAnalyzer.java             # Retries flaky public-demo failures (skips SkipException)
    │   │   │   └── RetryListener.java             # Global IAnnotationTransformer wiring RetryAnalyzer
    │   │   ├── pages/
    │   │   │   ├── BasePage.java                  # Explicit WebDriverWait helpers, hover, bot-check detector
    │   │   │   ├── demo/DemoLandingPage.java      # Live-verified selectors for www.opencart.com/?route=cms/demo
    │   │   │   ├── storefront/
    │   │   │   │   ├── HeaderComponent.java       # Shared search, currency switcher, mini-cart, menu, account nav
    │   │   │   │   ├── HomePage.java
    │   │   │   │   ├── SearchResultsPage.java
    │   │   │   │   ├── CategoryPage.java
    │   │   │   │   ├── ProductPage.java
    │   │   │   │   ├── CartPage.java
    │   │   │   │   └── RegisterPage.java
    │   │   │   └── admin/
    │   │   │       ├── AdminLoginPage.java
    │   │   │       ├── AdminDashboardPage.java
    │   │   │       └── AdminProductsPage.java     # Read-only product catalog verification (Java record ProductRow)
    │   │   ├── reporting/
    │   │   │   ├── ExtentManager.java             # Singleton ExtentSparkReporter
    │   │   │   └── ExtentTestManager.java         # ThreadLocal step logging
    │   │   └── utils/
    │   │       ├── PriceUtils.java                # BigDecimal parser for USD/EUR/GBP & cart badge counts
    │   │       ├── ScreenshotUtils.java           # Saves PNG + embeds Base64 in Extent report
    │   │       └── WaitUtils.java                 # Explicit wait helpers (zero Thread.sleep)
    │   └── resources/
    │       ├── config.properties
    │       └── log4j2.xml
    └── test/
        ├── java/com/opencart/automation/
        │   ├── base/BaseTest.java
        │   ├── dataproviders/TestDataProviders.java
        │   └── tests/
        │       ├── demo/DemoLandingTest.java
        │       ├── storefront/
        │       │   ├── SearchTest.java
        │       │   ├── CartTest.java
        │       │   ├── CurrencyAndSortTest.java
        │       │   └── RegistrationValidationTest.java
        │       └── admin/
        │           ├── AdminLoginTest.java
        │           └── AdminCatalogTest.java
        └── resources/
            ├── testng-smoke.xml                   # Live-verifiable OpenCart Demonstration landing suite
            ├── testng-storefront.xml              # Module 1: Store Front
            └── testng-admin.xml                   # Module 2: Administration Panel
```

## Design Highlights

- **Explicit Waits Only:** Zero `Thread.sleep` calls anywhere. Every AJAX transition (`#header-cart`, `#shopping-cart`, `#form-product`, `#form-currency`) synchronizes via `WebDriverWait` / `stalenessOf` / `textChanges`.
- **Resilient Locators:**
  - `DemoLandingPage` selectors were verified live against `https://www.opencart.com/index.php?route=cms/demo` (hover overlays revealed on `.demonstration-box img`).
  - Store Front and Administration selectors were verified directly against the official **OpenCart 4.0.2.3** Twig templates (`common/header.twig`, `common/currency.twig`, `common/cart.twig`, `product/category.twig`, `product/search.twig`, `product/product.twig`, `checkout/cart_list.twig`, `account/register.twig`, `admin/common/login.twig`, `admin/common/dashboard.twig`, `admin/catalog/product.twig`, `admin/catalog/product_list.twig`).
- **Bot / Human-Verification Gate Safety:** The public `https://demo.opencart.com/` host currently enforces a human-verification challenge. `BasePage.assertNoBotChallenge()` detects such gates passively and raises `BotChallengeDetectedException` (extending TestNG `SkipException`) so tests skip cleanly without attempting to bypass protections.
- **Read-Only Admin Assertions:** `AdminCatalogTest` filters and inspects products without mutating demo state.
- **Thread-Safe Parallel Execution:** `ThreadLocal<WebDriver>` and `ThreadLocal<ExtentTest>` support `parallel="tests"` or `parallel="methods"`.

## Running Tests

### 1. Run the live-verifiable Demo Landing smoke suite
```bash
mvn test "-DsuiteXml=src/test/resources/testng-smoke.xml"
```

### 2. Run the full suite (Demo + Store Front + Admin)
```bash
mvn test
```

### 3. Run individual modules
```bash
mvn test "-DsuiteXml=src/test/resources/testng-storefront.xml"
mvn test "-DsuiteXml=src/test/resources/testng-admin.xml"
```

### 4. Cross-browser & headed/headless overrides
```bash
mvn test "-Dbrowser=firefox" "-Dheadless=true"
mvn test "-Dbrowser=edge" "-Dheadless=false"
```

### 5. Run Store Front & Admin against a local / self-hosted OpenCart 4.x instance (recommended for unattended CI)
```bash
mvn test "-Dentry.viaDemoLanding=false" "-Dstorefront.url=http://localhost:8080/" "-Dadmin.url=http://localhost:8080/administration/" "-Dadmin.username=admin" "-Dadmin.password=admin"
```

## Reports & Logs

- **Extent HTML Report:** `target/extent-reports/OpenCart-Automation-Report.html` (includes embedded Base64 failure/skip screenshots)
- **Raw Screenshots:** `target/extent-reports/screenshots/`
- **Execution Logs:** `target/logs/automation.log` (rolling daily/10MB, retained 7 files)
