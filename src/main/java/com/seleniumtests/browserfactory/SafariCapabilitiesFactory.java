/*
 * Copyright 2021 www.seleniumtests.com
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.seleniumtests.browserfactory;

import org.openqa.selenium.Proxy;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.safari.SafariOptions;

import com.seleniumtests.driver.DriverConfig;

public class SafariCapabilitiesFactory implements ICapabilitiesFactory {

    public DesiredCapabilities createCapabilities(final DriverConfig cfg) {
        return new DesiredCapabilities(createOptions(cfg));
    }

    public SafariOptions createOptions(final DriverConfig cfg) {
        SafariOptions options = new SafariOptions();
        options.setAcceptInsecureCerts(true);

        if (cfg.getBrowserVersion() != null) {
            options.setBrowserVersion(cfg.getBrowserVersion());
        }

        if (cfg.getWebPlatform() != null) {
            options.setPlatformName(cfg.getWebPlatform().toString());
        }

        if (cfg.getProxyHost() != null) {
            Proxy proxy = cfg.getProxy();
            options.setProxy(proxy);
        }

        return options;
    }
}
