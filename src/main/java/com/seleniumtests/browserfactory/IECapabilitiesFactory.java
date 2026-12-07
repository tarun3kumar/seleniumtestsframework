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

import java.io.File;
import java.io.IOException;

import org.openqa.selenium.Proxy;
import org.openqa.selenium.ie.InternetExplorerOptions;
import org.openqa.selenium.remote.DesiredCapabilities;

import com.seleniumtests.driver.DriverConfig;
import com.seleniumtests.helper.FileUtility;
import com.seleniumtests.resources.WebDriverExternalResources;

public class IECapabilitiesFactory implements ICapabilitiesFactory {

    private void handleExtractResources() throws IOException {
        String dir = this.getClass().getResource("/").getPath();
        dir = FileUtility.decodePath(dir);
        if (!new File(dir).exists()) {
            FileUtility.extractJar(dir, WebDriverExternalResources.class);
        }
    }

    public DesiredCapabilities createCapabilities(final DriverConfig cfg) {
        return new DesiredCapabilities(createOptions(cfg));
    }

    public InternetExplorerOptions createOptions(final DriverConfig cfg) {
        InternetExplorerOptions options = new InternetExplorerOptions();
        options.setAcceptInsecureCerts(true);
        options.ignoreZoomSettings();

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

        options.introduceFlakinessByIgnoringSecurityDomains();
        return options;
    }
}
