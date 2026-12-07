package com.seleniumtests.driver;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

/** Custom listener registered through the webDriverListener parameter in testng.xml. */
public class RecordingWebDriverListener implements WebDriverListener {

    final List<String> events = new ArrayList<String>();

    @Override
    public void beforeGet(final WebDriver driver, final String url) {
        events.add("beforeGet " + url);
    }

    @Override
    public void afterGet(final WebDriver driver, final String url) {
        events.add("afterGet " + url);
    }

    @Override
    public void beforeClick(final WebElement element) {
        events.add("beforeClick");
    }

    @Override
    public void afterClick(final WebElement element) {
        events.add("afterClick");
    }
}
