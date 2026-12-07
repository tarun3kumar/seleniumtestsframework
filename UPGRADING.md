# Upgrading SeleniumTestsFramework

Breaking changes, behaviour changes and dependency changes for each release, newest first. For setup and usage, see the [README](README.md).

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
