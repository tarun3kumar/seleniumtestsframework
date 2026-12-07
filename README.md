# SeleniumTestsFramework

SeleniumTestsFramework (STF) is a test automation library built on [WebDriver](https://www.selenium.dev/), [TestNG](https://testng.org/) and [Maven](https://maven.apache.org/). It produces step-by-step HTML reports and uses [Appium](https://appium.io/) to test mobile web sites and mobile apps.

![STF test report](STFTestReport.png)

**Tested versions (8.0.0):** Selenium 4.54.0, TestNG 7.12.0, Appium java-client 11.1.0, Java 25.0.4.1 (bytecode targets Java 11), Maven 3.9.16, Chrome 158.0.8127.108 on macOS (Apple silicon). Only Chrome was tested: `RegistrationTest.registerWithValidUserData` (two data rows) passed with `mvn clean verify` in a visible window, also with `eventFiringWebDriver=true`, and headless with `mvn clean test -DsuiteXmlFile=...`. The listener tests in `ListenerMigrationTest` use a fake driver and no browser. Firefox, Safari, Internet Explorer, Appium (including `android-testng.xml`), Selenium Grid and Sauce Labs sessions were **not** tested for this release.

## Requirements

* Java 11 or later
* Maven (tested with 3.9.16)
* Chrome or Firefox for desktop web tests. `chromedriver` and `geckodriver` are resolved automatically by [WebDriverManager](https://github.com/bonigarcia/webdrivermanager). To use your own binary, set `-Dwebdriver.chrome.driver=/path` or `-Dwebdriver.gecko.driver=/path`.
* For mobile tests, a running Appium server and a device or emulator

There is no Edge support in the framework yet.

## Build

Compile:

```bash
mvn clean compile
```

Build the jars and install them into your local Maven repository, without running tests:

```bash
mvn clean install -DskipTests
```

Then depend on it from your test project:

```xml
<dependency>
    <groupId>com.seleniumtests</groupId>
    <artifactId>seleniumtestsframework</artifactId>
    <version>8.0.0</version>
</dependency>
```

Signing and publishing are in the `release` profile (`-Prelease`), so a normal build needs no GPG key.

## Run tests

With Chrome installed, this builds the library and runs the tests in `testng.xml`: the sample test (`RegistrationTest.registerWithValidUserData`) in a local Chrome window against a live page on seleniumtests.com, and the listener tests, which need no browser. No device is needed:

```bash
mvn clean verify
```

The Android mobile-site suite is in `android-testng.xml`. It needs a running Appium server and a device or emulator, so set `appiumServerURL` and `deviceName` in that file to match yours, then run:

```bash
mvn clean verify -DsuiteXmlFile=android-testng.xml
```

`-DsuiteXmlFile` selects any other suite file too. For example, save this as `chrome-suite.xml`:

```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="Chrome sample" verbose="1">
    <listeners>
        <listener class-name="com.seleniumtests.reporter.SeleniumTestsReporter"/>
        <listener class-name="com.seleniumtests.core.TestRetryListener"/>
    </listeners>
    <parameter name="appURL" value="http://www.seleniumtests.com/2015/12/test-registration-page.html"/>
    <parameter name="browser" value="*chrome"/>
    <parameter name="runMode" value="LOCAL"/>
    <test name="Registration">
        <parameter name="testType" value="Web"/>
        <groups><run><include name="registerWithValidUserData"/></run></groups>
        <classes><class name="com.seleniumtests.tests.RegistrationTest"/></classes>
    </test>
</suite>
```

and run it:

```bash
mvn clean test -DsuiteXmlFile=chrome-suite.xml
```

The report is written to `target/surefire-reports/SeleniumTestReport.html`.

The framework has no headless switch. For the headless sample run, the suite had an extra `<parameter name="chromeBinaryPath" value="/path/to/headless-chrome.sh"/>`, pointing at this executable script (macOS path):

```bash
#!/bin/sh
exec "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new "$@"
```

## Features

* **Step-by-step HTML report** with the actions performed on each element, screenshots, page source and per-test pass, fail and skip counts
* **Page objects** (`PageObject`, `WebPageSection`) and typed elements: button, check box, image, label, link, radio button, select list, table and text field
* **Explicit and implicit waits** with configurable timeouts
* **Browsers:** Chrome, Firefox, Safari and Internet Explorer, run locally or on a Selenium Grid (`runMode=ExistingGrid`, `webDriverGrid`)
* **Mobile:** Android and iOS web and app tests through Appium
* **Sauce Labs** sessions (`browser=*saucelabs`, `sauceLabsURL`)
* **Soft assertions** through `CustomAssertion` (`softAssertEnabled`)
* **Retries:** a failed test is retried up to three times (`TestRetryListener`)
* **Data-driven tests** from CSV or Excel (`.xls`) files, with row filtering (`SpreadSheetHelper`, `Filter`)
* **WebDriver event listeners:** screenshots on driver exceptions, your own listeners (`webDriverListener`) and browser console error checks (`eventFiringWebDriver`)
* **Report plugins** configured through `pluginConfigPath`
* **Configuration** through TestNG suite parameters or system properties, for example proxy, user agent, browser binary and Firefox profile

## Upgrading to 8.0.0

Selenium moves from 4.16.1 to 4.54.0 and Appium `java-client` from 9.0.0 to 11.1.0. Java 11 is still the minimum. Selenium 4.54.0 no longer has `EventFiringWebDriver`, `WebDriverEventListener` or `AbstractWebDriverEventListener`, so listeners now implement `WebDriverListener` and are attached with `EventFiringDecorator`. **Custom listeners written for 7.x must be rewritten.** One left unchanged fails with `NoClassDefFoundError` when the driver is set up. If your tests use Selenium or Appium classes directly, check them against the new versions too.

### Changed public API

All names are under `com.seleniumtests`.

| Class and method | Change |
|---|---|
| `driver.CustomEventFiringWebDriver` | Class removed, with its constructor, `setFileDetector(FileDetector)`, `getFileDetector()`, `getWebDriver()` and the methods inherited from `EventFiringWebDriver` (such as `register` and `unregister`). The file detector was never applied to the browser session |
| `driver.DriverConfig.getWebDriverListeners()` | Returns `ArrayList<WebDriverListener>` |
| `driver.DriverConfig.setWebDriverListeners(ArrayList)` | Takes `ArrayList<WebDriverListener>` |
| `driver.DriverConfig.setWebDriverListeners(String)` | Same signature; the named classes must implement `WebDriverListener` |
| `driver.WebUIDriver.getWebDriver()`, `getWebDriver(Boolean)` | Same signatures. With listeners, the driver is a decorator proxy, not an `EventFiringWebDriver`. It still implements `JavascriptExecutor`, `TakesScreenshot`, `HasCapabilities` and `WrapsDriver` |
| `driver.WebUIDriver.getNativeWebDriver()` | Same signature. Returns the undecorated driver, also when no listener is registered (7.x threw `ClassCastException` then) |
| `driver.WebUIDriver.handleListeners(WebDriver)` (protected) | Same signature. Builds one `EventFiringDecorator` for all listeners, including the console check |
| `driver.DriverExceptionListener` | Implements `WebDriverListener` instead of `WebDriverEventListener` |
| `driver.DriverExceptionListener.onException(Throwable, WebDriver)` | Replaced by `onError(Object, Method, Object[], InvocationTargetException)` |
| `driver.DriverExceptionListener.throwsExceptions()` | New, returns `true` |
| `driver.DriverExceptionListener` empty callbacks | Removed: `beforeNavigateTo`, `afterNavigateTo`, `beforeNavigateBack`, `afterNavigateBack`, `beforeNavigateForward`, `afterNavigateForward`, `beforeNavigateRefresh`, `afterNavigateRefresh`, `beforeClickOn`, `afterClickOn`, `beforeFindBy`, `afterFindBy`, `beforeChangeValueOf`, `afterChangeValueOf`, `beforeScript`, `afterScript`, `beforeSwitchToWindow`, `afterSwitchToWindow`, `beforeAlertAccept`, `afterAlertAccept`, `beforeAlertDismiss`, `afterAlertDismiss`, `beforeGetScreenshotAs`, `afterGetScreenshotAs`, `beforeGetText`, `afterGetText` |
| `core.CustomEventListener` | Implements `WebDriverListener` instead of extending `AbstractWebDriverEventListener` |
| `core.CustomEventListener.beforeNavigateTo`, `afterNavigateTo` | Replaced by `beforeGet`, `afterGet`, and `beforeTo`, `afterTo` (with a `String` and with a `URL`) |
| `core.CustomEventListener.beforeClickOn`, `afterClickOn` | Replaced by `beforeClick`, `afterClick` |
| `core.CustomEventListener(WebDriver)` | New constructor; the no-argument one remains |
| `core.CustomEventListener.throwsExceptions()` | New, returns `true` |

### Behaviour changes

* **Exceptions thrown by your listener:** 7.x always passed them to the test. Now they do only if the listener's `throwsExceptions()` returns `true`; otherwise Selenium logs them. This includes exceptions thrown from `onError`, which then replace the driver's exception, as before.
* **Order:** every event now reaches listeners in registration order: the console check (`eventFiringWebDriver`), then your `webDriverListener` classes, then the exception listener. In 7.x, "before" events ran in the reverse order.
* **`onError` coverage:** your listener's `onError` is also called for failed navigation, alert, window and options calls. The framework's exception listener still reacts only to failed driver and element calls.
* When the console check finds a severe error around a click, it now logs the element; 7.x threw `ClassCastException` there.

### Custom listeners

Before (7.x):

```java
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.AbstractWebDriverEventListener;

public class LoggingListener extends AbstractWebDriverEventListener {

    @Override
    public void beforeNavigateTo(String url, WebDriver driver) {
        System.out.println("Opening " + url);
    }

    @Override
    public void afterClickOn(WebElement element, WebDriver driver) {
        System.out.println("Clicked " + element);
    }

    @Override
    public void onException(Throwable error, WebDriver driver) {
        System.out.println("Failed: " + error.getMessage());
    }
}
```

After (8.0.0):

```java
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

public class LoggingListener implements WebDriverListener {

    // driver.get(url)
    @Override
    public void beforeGet(WebDriver driver, String url) {
        System.out.println("Opening " + url);
    }

    // driver.navigate().to(url), which PageObject uses
    @Override
    public void beforeTo(WebDriver.Navigation navigation, String url) {
        System.out.println("Opening " + url);
    }

    @Override
    public void afterClick(WebElement element) {
        System.out.println("Clicked " + element);
    }

    @Override
    public void onError(Object target, Method method, Object[] args, InvocationTargetException e) {
        System.out.println("Failed: " + e.getTargetException().getMessage());
    }
}
```

To let an exception thrown by your listener fail the test, also add:

```java
@Override
public boolean throwsExceptions() {
    return true;
}
```

Register it in your suite file, as before. The class must be public with a public no-argument constructor; separate several classes with commas, without spaces.

```xml
<parameter name="webDriverListener" value="com.example.LoggingListener"/>
```

### Appium

**Appium was not tested for this release.**

* `java-client` is 11.1.0. The framework's own public methods did not change because of it.
* Appium 2 and later servers use `/` as the default base path, not `/wd/hub`. `android-testng.xml` still has `appiumServerURL` set to `http://localhost:4723/wd/hub`; change it to `http://localhost:4723`, or start the server with `--base-path=/wd/hub`.

## Upgrading to 7.0.0

**Tested with:** Selenium 4.16.1, TestNG 7.12.0, Appium java-client 9.0.0, Java 25.0.4.1 (Java 11 minimum).

7.0.x used Selenium 4.16.1 and kept the 6.x listener API. Both change in 8.0.0, described above.

### Removed or changed public methods

| Class | Change |
|---|---|
| `SeleniumTestsDefaultSuite` | `getObjectFactory2()` removed (TestNG removed `IObjectFactory2`) |
| `SeleniumTestsDefaultSuite` | `getObjectFactory()` now returns `ITestObjectFactory` instead of `IObjectFactory` |
| `SeleniumTestPlan` | `beforeTestSuite(ITestContext)` is no longer annotated `@BeforeSuite`; the new `beforeSuiteSetUp()` carries the annotation and calls it. Overrides of `beforeTestSuite` are still called |
| `ChromeCapabilitiesFactory`, `FirefoxCapabilitiesFactory`, `IECapabilitiesFactory`, `SafariCapabilitiesFactory` | New `createOptions(DriverConfig)`. Local drivers are now built from it, so **an override of `createCapabilities` no longer affects local runs**; override `createOptions` instead. `createCapabilities` is still used for Grid |

### Behaviour changes

* Capabilities follow the W3C standard. `takesScreenshot`, `acceptSslCerts` and `javascriptEnabled` are no longer sent; insecure certificates are accepted through `acceptInsecureCerts`.
* `enableJavascript=false` now only affects the Firefox profile.
* `chromeBinaryPath` and `firefoxBinaryPath` are set on the browser options.
* Sauce Labs capabilities are sent as `platformName`, `browserVersion` and `sauce:options`.
* The proxy setting no longer configures an FTP proxy.
* `ScreenShotRemoteWebDriver.getScreenshotAs` no longer checks the `takesScreenshot` capability.
* `HtmlElement.mouseOver`, `mouseDown` and `mouseUp` use the Selenium `Actions` API.
* `PageObject.getElement` now logs the locator when an element is not found.

### Dependency changes

* Java 11 is the minimum (was 8).
* `selenium-server` is replaced by `selenium-java`.
* `operadriver` and `htmlunit-driver` are removed.
* `log4j` is replaced by [reload4j](https://reload4j.qos.ch/), which keeps the same packages.
* `commons-httpclient` is replaced by `httpclient`.
* Guice is 5.1.0, and JAXB is now an explicit dependency.
* If your tests use Selenium or Appium classes directly, you also need to move to the Selenium 4 and java-client 9 APIs.

### 7.0.1

Dependency security updates: `commons-io` 2.6 → 2.22.0, `org.json:json` 20070829 → 20260814, `junit` 4.11 → 4.13.2, and Apache Velocity `velocity` 1.6.2 → `velocity-engine-core` 2.4.1. The Appium `java-client` update was left for 8.0.0.

With the new Velocity, `commons-lang` 2.x and `commons-collections` are no longer pulled in, so declare them yourself if your tests use them. `commons-lang3` is now a direct dependency, and Velocity no longer writes `velocity.log`.

## Further reading

These articles describe earlier versions of STF, so some details differ from 8.0.0.

* [STF features](https://www.seleniumtests.com/2013/10/announcing-selenium-tests-automation.html)
* [Report snapshots](https://www.seleniumtests.com/2013/12/stf-test-report-snapshots.html)
* [5 minute guide](https://www.seleniumtests.com/2013/12/5-minutes-guides-to-using-selenium.html)
* [Installing STF](https://www.seleniumtests.com/2013/10/installing-selenium-tests-framework.html)
* [Parameters used in STF](https://www.seleniumtests.com/2014/04/parameters-used-in-selenium-tests-framework.html)
* [Setting up your own custom driver](https://www.seleniumtests.com/2013/01/set-up-driver-in-selenium-tests.html)
* [STF and mobile device automation](https://www.seleniumtests.com/2015/07/stf-and-android-test-automation.html)
* [Sample project using STF](https://github.com/tarun3kumar/seleniumtests)

## Contributing

Questions, bug reports and feature requests are welcome as [issues](https://github.com/tarun3kumar/seleniumtestsframework/issues). To contribute code, fork the repository and open a [pull request](https://github.com/tarun3kumar/seleniumtestsframework/pulls). Please check that `mvn clean verify -DskipTests` passes and say which tests you ran.

## License

[Apache License 2.0](LICENSE). See also [NOTICE](NOTICE).
