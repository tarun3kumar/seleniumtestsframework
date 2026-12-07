# SeleniumTestsFramework

SeleniumTestsFramework (STF) is a test automation library built on [WebDriver](https://www.selenium.dev/), [TestNG](https://testng.org/) and [Maven](https://maven.apache.org/). It produces step-by-step HTML reports and uses [Appium](https://appium.io/) to test mobile web sites and mobile apps.

![STF test report](STFTestReport.png)

**Tested versions (8.0.0):** Selenium 4.54.0, TestNG 7.12.0, Appium java-client 11.1.0, Java 25.0.4.1 (bytecode targets Java 11), Maven 3.9.16, Chrome 158.0.8127.108 on macOS (Apple silicon). Only Chrome was tested: `RegistrationTest.registerWithValidUserData` (two data rows) passed with `mvn clean verify` in a visible window, also with `eventFiringWebDriver=true`, and headless with `mvn clean test -DsuiteXmlFile=...`. The listener tests in `ListenerMigrationTest` use a fake driver and no browser. Firefox, Safari, Internet Explorer, Appium (including `android-testng.xml`), Selenium Grid and Sauce Labs sessions were **not** tested for this release.

## Quick start

With Java 11 or later, Maven and Chrome installed:

```bash
mvn clean verify
```

This builds the library and runs `testng.xml`: a sample test in a local Chrome window against a live page on seleniumtests.com, and listener tests that need no browser. The report is written to `target/surefire-reports/SeleniumTestReport.html`.

## Requirements

* Java 11 or later
* Maven (tested with 3.9.16)
* Chrome or Firefox for desktop web tests. `chromedriver` and `geckodriver` are resolved automatically by [WebDriverManager](https://github.com/bonigarcia/webdrivermanager). To use your own binary, set `-Dwebdriver.chrome.driver=/path` or `-Dwebdriver.gecko.driver=/path`.
* For mobile tests, a running Appium server and a device or emulator

There is no Edge support in the framework yet.

## Build and run

Install the library into your local Maven repository, without running tests:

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

Run another suite file with `-DsuiteXmlFile`. For `android-testng.xml`, first start an Appium server and a device or emulator, and set `appiumServerURL` and `deviceName` in the file:

```bash
mvn clean verify -DsuiteXmlFile=android-testng.xml
```

The framework has no headless switch. To run Chrome headless, add a `chromeBinaryPath` parameter to your suite, pointing at an executable `#!/bin/sh` script with this command (macOS path):

```bash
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

## Upgrading

**Breaking change in 8.0.0:** WebDriver listeners now use `WebDriverListener` and `EventFiringDecorator` instead of `EventFiringWebDriver`, so custom listeners must be rewritten.
See [UPGRADING.md](UPGRADING.md) for the 8.0.0, 7.0.0 and 7.0.1 notes.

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
