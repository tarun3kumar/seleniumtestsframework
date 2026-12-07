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

package com.seleniumtests.tests;

import org.testng.annotations.Test;

import com.seleniumtests.core.SeleniumTestPlan;
import com.seleniumtests.webpage.JSErrorPage;


public class JSErrorTest extends SeleniumTestPlan {

    // Disabled: the demo page with JavaScript errors, http://webdriverjsdemo.github.io/error/,
    // returns 404 and no live equivalent was found. Re-enable once appURL points to such a page.
    @Test(enabled = false, groups = {"jsErrorTest"},
            description = "jsErrorTest")
    public void jsErrorTest() throws Exception {

        new JSErrorPage(true);
    }

}
