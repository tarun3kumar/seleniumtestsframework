package com.seleniumtests.core;

import com.seleniumtests.driver.WebUIDriver;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.support.events.WebDriverListener;

import java.net.URL;
import java.util.logging.Level;

/**
 * Created by tarun on 12.07.16.
 *
 * Fails on severe browser console errors around navigation and clicks.
 */
public class CustomEventListener implements WebDriverListener {

    boolean isJSErrorFound;

    // navigation events carry no driver, so keep the one given at registration
    private final WebDriver webDriver;

    public CustomEventListener() {
        this(null);
    }

    public CustomEventListener(WebDriver webDriver) {
        this.webDriver = webDriver;
    }

    private void logErrors(String url, LogEntries logEntries) {
        if (logEntries.getAll().size() == 0) {
            TestLogging.log("********* No Severe Error on Browser Console *********", true);
        } else {
            for (LogEntry logEntry : logEntries) {
                if (logEntry.getLevel().equals(Level.SEVERE)) {
                    TestLogging.log("URL: "+url);
                    TestLogging.logWebStep("Time stamp: " + logEntry.getTimestamp() + ", " +
                            "Log level: " + logEntry
                            .getLevel() + ", Log message: " + logEntry.getMessage(), true);
                    isJSErrorFound = true;
                }
            }
            assert !isJSErrorFound;
        }
    }

    private void logErrors(String event, WebElement element, LogEntries logEntries) {
        if (logEntries.getAll().size() == 0) {
            TestLogging.log("********* No Severe Error on Browser Console *********", true);
        } else {
            for (LogEntry logEntry : logEntries) {
                if (logEntry.getLevel().equals(Level.SEVERE)) {
                    TestLogging.log("Sever Console Error on Browser "+event+" clicking " +
                            "element: " + element);
                    TestLogging.logWebStep("Time stamp: " + logEntry.getTimestamp() + ", " +
                            "Log level: " + logEntry
                            .getLevel() + ", Log message: " + logEntry.getMessage(), true);
                    isJSErrorFound = true;
                }
            }
            assert !isJSErrorFound;
        }
    }

    private WebDriver currentDriver() {
        return webDriver != null ? webDriver : WebUIDriver.getNativeWebDriver();
    }

    private WebDriver driverOf(WebElement element) {
        return element instanceof WrapsDriver ? ((WrapsDriver) element).getWrappedDriver() : currentDriver();
    }

    private LogEntries getBrowserLogs(WebDriver webDriver) {
        return webDriver.manage().logs().get(LogType.BROWSER);
    }

    // the console check fails the test, so its errors must reach the caller
    @Override
    public boolean throwsExceptions() {
        return true;
    }

    @Override
    public void beforeGet(WebDriver driver, String url) {
        logErrors(url, getBrowserLogs(driver));
    }

    @Override
    public void afterGet(WebDriver driver, String url) {
        logErrors(url, getBrowserLogs(driver));
    }

    @Override
    public void beforeTo(WebDriver.Navigation navigation, String url) {
        logErrors(url, getBrowserLogs(currentDriver()));
    }

    @Override
    public void afterTo(WebDriver.Navigation navigation, String url) {
        logErrors(url, getBrowserLogs(currentDriver()));
    }

    @Override
    public void beforeTo(WebDriver.Navigation navigation, URL url) {
        logErrors(String.valueOf(url), getBrowserLogs(currentDriver()));
    }

    @Override
    public void afterTo(WebDriver.Navigation navigation, URL url) {
        logErrors(String.valueOf(url), getBrowserLogs(currentDriver()));
    }

    @Override
    public void beforeClick(WebElement element) {
        logErrors("before", element, getBrowserLogs(driverOf(element)));
    }

    @Override
    public void afterClick(WebElement element) {
        logErrors("after", element, getBrowserLogs(driverOf(element)));
    }
}
