package com.seleniumtests.driver;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.seleniumtests.core.SeleniumTestPlan;
import com.seleniumtests.customexception.WebSessionEndedException;

/**
 * Listener behavior on a fake driver, no browser needed. Run it from testng.xml, which sets the webDriverListener
 * parameter.
 */
public class ListenerMigrationTest extends SeleniumTestPlan {

    private static final String SESSION_LOST = "cannot forward the request Connection to node refused";

    @Test
    public void sessionEndedExceptionFromExceptionListenerReachesCaller() {
        WebDriverException lost = new WebDriverException(SESSION_LOST);
        WebDriver driver = new WebUIDriver().handleListeners(fakeDriver(lost));
        WebElement element = driver.findElement(By.id("any"));

        WebUIDriver.setWebDriver(driver);
        WebSessionEndedException fromDriver = Assert.expectThrows(WebSessionEndedException.class, driver::getTitle);
        Assert.assertSame(fromDriver.getCause(), lost);
        Assert.assertNull(WebUIDriver.getWebDriver(), "the dead session should be dropped");

        WebSessionEndedException fromElement = Assert.expectThrows(WebSessionEndedException.class, element::click);
        Assert.assertSame(fromElement.getCause(), lost);
    }

    @Test
    public void otherDriverErrorsReachCallerUnchanged() {
        WebDriverException failure = new WebDriverException("some other failure");
        WebDriver driver = new WebUIDriver().handleListeners(fakeDriver(failure));

        Assert.assertSame(Assert.expectThrows(WebDriverException.class, driver::getTitle), failure);
    }

    @Test
    public void exceptionFromListenerEventReachesCallerUnwrapped() {
        WebSessionEndedException failure = new WebSessionEndedException();
        WebUIDriver webUIDriver = new WebUIDriver();
        webUIDriver.getConfig().setWebDriverListeners(new ArrayList<>(List.of(new ThrowingListener(failure))));
        WebDriver driver = webUIDriver.handleListeners(fakeDriver(null));

        Assert.assertSame(Assert.expectThrows(WebSessionEndedException.class, () -> driver.get("about:blank")),
                failure);
    }

    @Test
    public void listenersFromWebDriverListenerParameterAreInvoked() {
        WebUIDriver webUIDriver = new WebUIDriver();
        List<WebDriverListener> listeners = webUIDriver.getConfig().getWebDriverListeners();
        Assert.assertEquals(listeners.size(), 2, "custom listener and DriverExceptionListener");
        RecordingWebDriverListener recorder = (RecordingWebDriverListener) listeners.get(0);
        WebDriver raw = fakeDriver(null);

        WebDriver driver = webUIDriver.handleListeners(raw);
        driver.get("about:blank");
        driver.findElement(By.id("any")).click();

        Assert.assertEquals(recorder.events,
                List.of("beforeGet about:blank", "afterGet about:blank", "beforeClick", "afterClick"));
        Assert.assertTrue(driver instanceof JavascriptExecutor);
        Assert.assertTrue(driver instanceof TakesScreenshot);
        Assert.assertTrue(driver instanceof HasCapabilities);
        WebUIDriver.setWebDriver(driver);
        Assert.assertSame(WebUIDriver.getNativeWebDriver(), raw);
    }

    /** Throws from an event method, as a listener that detects a dead session would. */
    public static class ThrowingListener implements WebDriverListener {

        private final RuntimeException failure;

        ThrowingListener(final RuntimeException failure) {
            this.failure = failure;
        }

        @Override
        public boolean throwsExceptions() {
            return true;
        }

        @Override
        public void beforeGet(final WebDriver driver, final String url) {
            throw failure;
        }
    }

    /** getTitle and element click throw the given error, if any; other calls do nothing. */
    private static WebDriver fakeDriver(final RuntimeException error) {
        WebElement element = fake(error, "click", null, WebElement.class);
        return fake(error, "getTitle", element, WebDriver.class, JavascriptExecutor.class, TakesScreenshot.class,
                HasCapabilities.class);
    }

    @SuppressWarnings("unchecked")
    private static <T> T fake(final RuntimeException error, final String failingMethod, final WebElement element,
            final Class<?>... interfaces) {
        return (T) Proxy.newProxyInstance(ListenerMigrationTest.class.getClassLoader(), interfaces,
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "equals":
                            return proxy == args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "toString":
                            return "fake " + interfaces[0].getSimpleName();
                        case "findElement":
                            return element;
                        default:
                            if (error != null && method.getName().equals(failingMethod)) {
                                throw error;
                            }

                            return null;
                    }
                });
    }
}
