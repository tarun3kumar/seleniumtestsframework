package com.seleniumtests.browserfactory;

import com.seleniumtests.core.SeleniumTestsContext;
import com.seleniumtests.core.SeleniumTestsContextManager;
import com.seleniumtests.driver.DriverConfig;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.util.HashMap;
import java.util.Map;

public class SauceLabsCapabilitiesFactory implements ICapabilitiesFactory {
    @Override
    public DesiredCapabilities createCapabilities(final DriverConfig cfg) {

        final DesiredCapabilities capabilities = new DesiredCapabilities();

        capabilities.setCapability("browserName", cfg.getBrowserName());
        capabilities.setCapability("platformName", cfg.getPlatform());
        capabilities.setCapability("browserVersion", cfg.getVersion());

        final Map<String, Object> sauceOptions = new HashMap<String, Object>();
        sauceOptions.put("name",
            SeleniumTestsContextManager.getThreadContext().getAttribute(SeleniumTestsContext.TEST_METHOD_SIGNATURE));
        capabilities.setCapability("sauce:options", sauceOptions);

        return capabilities;
    }
}
