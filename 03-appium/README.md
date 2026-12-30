# Section 3 — Mobile Automation (Appium 2, Java, TestNG, Maven)

Page Object Model (POM) test suite for the Sauce Labs **My Demo App RN** Android APK (`Android-MyDemoAppRN.1.3.0.build-244.apk`).

## Project Structure

```text
03-appium/
├── pom.xml
├── testng.xml
└── src/test/
    ├── java/com/sycamore/qa/
    │   ├── pages/
    │   │   ├── BasePage.java
    │   │   ├── MenuPage.java
    │   │   ├── CatalogPage.java
    │   │   ├── LoginPage.java
    │   │   ├── ProductDetailsPage.java
    │   │   ├── CartPage.java
    │   │   └── CheckoutPage.java
    │   ├── tests/
    │   │   ├── BaseTest.java
    │   │   ├── LoginTests.java
    │   │   └── CheckoutValidationTests.java
    │   └── utils/
    │       └── ConfigReader.java
    └── resources/
        ├── config.properties
        └── testdata.properties
```

## Rules Compliance

- **No `Thread.sleep`**: all waits use `WebDriverWait` + `ExpectedConditions` inside `BasePage`.
- **No hardcoded test data**: credentials, shipping details, and expected validation messages live in `src/test/resources/testdata.properties` and are passed via TestNG `@DataProvider` / `ConfigReader`.
- **Locator strategy**: uses `AppiumBy.accessibilityId(...)` exclusively (no XPath).
- **Clear assertion messages**: every `Assert.assertTrue(...)` explains what was expected and why it failed.
- **Package separation**: page classes live in `com.sycamore.qa.pages`, tests in `com.sycamore.qa.tests`, and config helpers in `com.sycamore.qa.utils`.

## Prerequisites & One-Time Setup

1. Ensure **Java 17+**, **Maven**, and **ANDROID_HOME** are set on your shell:
   ```bash
   export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.0.5.jdk/Contents/Home
   export ANDROID_HOME="$HOME/Library/Android/sdk"
   export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
   ```
2. Install Maven (if not already installed):
   ```bash
   brew install maven
   ```
3. Install Appium 2 and the `uiautomator2` driver:
   ```bash
   npm install -g appium
   appium driver install uiautomator2
   ```
4. Download the demo APK into `03-appium/apps/`:
   ```bash
   mkdir -p 03-appium/apps
   curl -L -o 03-appium/apps/Android-MyDemoAppRN.1.3.0.build-244.apk \
     https://github.com/saucelabs/my-demo-app-rn/releases/download/v1.3.0/Android-MyDemoAppRN.1.3.0.build-244.apk
   ```

## Exact Command to Run the Tests

1. Start an Android emulator and verify it appears in `adb devices`.
2. Start the Appium server in one terminal:
   ```bash
   appium
   ```
3. Run the TestNG suite in another terminal:
   ```bash
   cd 03-appium
   mvn test
   ```

You can also override config values at runtime without editing files, for example:
```bash
mvn test -Dapp.path=/absolute/path/to/Android-MyDemoAppRN.1.3.0.build-244.apk -Ddevice.name="Pixel_8_API_35"
```
