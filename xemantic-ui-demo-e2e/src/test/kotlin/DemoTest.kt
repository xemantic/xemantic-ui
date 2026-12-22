/*
 * Copyright 2026 Kazimierz Pogoda / Xemantic
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package com.xemantic.ui.demo

import com.microsoft.playwright.Browser
import com.microsoft.playwright.BrowserType
import com.microsoft.playwright.Locator
import com.microsoft.playwright.Page
import com.microsoft.playwright.Playwright
import com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat
import com.microsoft.playwright.options.AriaRole
import com.microsoft.playwright.options.ColorScheme
import com.microsoft.playwright.options.ReducedMotion
import com.xemantic.kotlin.test.assert
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.TestInstance
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.nio.file.Path
import java.util.regex.Pattern
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.test.Test

/**
 * The web demo as a user meets it: what webpack bundled, served, and displayed by a browser.
 *
 * The tests of the modules tell what a component adds to the document, and what its view model does.
 * Here is only what none of them can see: the style sheets and the font the build puts together being at work,
 * and the components being one application. What is asked is therefore what the browser made of the page,
 * like a computed color, never the classes it was told with.
 *
 * Where the page settles later than the action returns, as a theme is collected, and a backdrop fades in,
 * the assertion is one of Playwright, which waits for it.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DemoTest {

    private lateinit var server: DemoServer
    private lateinit var playwright: Playwright
    private lateinit var browser: Browser

    @BeforeAll
    fun startBrowser() {
        server = DemoServer(Path.of(System.getProperty("xemantic.ui.demo.distribution")))
        // the Chrome of the machine, which the tests of the web modules need anyway, instead of one downloaded by Playwright
        playwright = Playwright.create(
            Playwright.CreateOptions().setEnv(mapOf("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD" to "1"))
        )
        browser = playwright.chromium().launch(
            BrowserType.LaunchOptions()
                .setChannel("chrome")
                // WebGL drawn by the processor where there is no graphics card, as on the machines the workflows run on
                .setArgs(listOf("--enable-unsafe-swiftshader"))
        )
    }

    @AfterAll
    fun stopBrowser() {
        browser.close()
        playwright.close()
        server.close()
    }

    @Test
    fun `should start in the color scheme the browser prefers`() {
        // when
        val light = demo(colorScheme = ColorScheme.LIGHT) { backgroundLightness() }
        val dark = demo(colorScheme = ColorScheme.DARK) { backgroundLightness() }

        // then
        assert(light > 0.8)
        assert(dark < 0.2)
    }

    @Test
    fun `should switch the theme and start with it again when reloaded`() = demo(colorScheme = ColorScheme.LIGHT) {
        // when
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Switch to dark mode")).click()

        // then
        assertThat(getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Switch to light mode"))).isVisible()
        assert(backgroundLightness() < 0.2)

        // when
        reload()

        // then
        assertThat(getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Switch to light mode"))).isVisible()
        assert(backgroundLightness() < 0.2)
    }

    @Test
    fun `should keep the theme switcher at the bottom of the rail of a wide window`() = demo(width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))

        // when
        val railBox = rail.boundingBox()!!
        val switcherBox = rail.getByRole(
            AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Switch to dark mode")
        ).boundingBox()!!
        val lastLinkBox = rail.getByRole(AriaRole.LINK).last().boundingBox()!!

        // then
        assert(railBox.height == 800.0) // the height of the window
        // at the bottom, only the padding of the rail below it, and far from the destinations
        assert(railBox.y + railBox.height - (switcherBox.y + switcherBox.height) < 32)
        assert(switcherBox.y - (lastLinkBox.y + lastLinkBox.height) > 200)
        // in the middle of the rail
        assert(switcherBox.x + switcherBox.width / 2 == railBox.x + railBox.width / 2)
    }

    @Test
    fun `should name the theme next to the icon of the switcher once the rail is expanded`() = demo(width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val link = rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Features"))
        val collapsed = rail.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Switch to dark mode"))

        val menuButton = rail.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Menu").setExact(true))

        // then
        assertThat(collapsed).hasText("dark_mode") // the icon only
        val collapsedBox = collapsed.boundingBox()!!
        val collapsedMenuBox = menuButton.boundingBox()!!
        // a round button, right below the menu button
        assert(collapsedBox.width == collapsedBox.height)
        assert(collapsedBox.x == collapsedMenuBox.x)
        assert(collapsedBox.width == collapsedMenuBox.width)
        val collapsedIconBox = collapsed.locator("i").boundingBox()!!
        // the icon of the menu button as far from the top as the one of the switcher is from the bottom
        val collapsedMenuIconBox = menuButton.locator("i").boundingBox()!!
        // but for a fraction of a pixel, as below
        assert(kotlin.math.abs(collapsedMenuIconBox.y - (800 - (collapsedIconBox.y + collapsedIconBox.height))) < 1)

        // when
        menuButton.click()
        rail.settle() // its items move, and their boxes are measured below

        // then
        val switcher = rail.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Dark mode"))
        assertThat(switcher.locator("span")).hasText("Dark mode")
        val iconBox = switcher.locator("i").boundingBox()!!
        val nameBox = switcher.locator("span").boundingBox()!!
        // the name next to the icon, as the label of a destination is
        assert(nameBox.x > iconBox.x + 20)
        assert(iconBox.x == link.locator("i").boundingBox()!!.x)
        assert(nameBox.x == link.locator("span").boundingBox()!!.x)
        // neither the icon of the switcher, nor the menu button, moved when the rail expanded
        assert(iconBox.x == collapsedIconBox.x)
        assert(iconBox.y == collapsedIconBox.y)
        assert(kotlin.math.abs(menuButton.locator("i").boundingBox()!!.y - collapsedMenuIconBox.y) < 1)
        // but for what is left of the transition BeerCSS moves it with, a fraction of a pixel
        assert(kotlin.math.abs(menuButton.boundingBox()!!.x - collapsedMenuBox.x) < 1)

        // when
        switcher.click()

        // then
        assertThat(rail.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Light mode"))).isVisible()
        assert(backgroundLightness() < 0.2)
    }

    @Test
    fun `should fill the icon of the destination the user is at`() = demo(location = "/features") {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val fill = "icon => getComputedStyle(icon).fontVariationSettings"

        // when
        val active = rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Features")).locator("i").evaluate(fill)
        val other = rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Home")).locator("i").evaluate(fill)

        // then
        assert(active == "\"FILL\" 1")
        assert(other != active)
    }

    @Test
    fun `should keep the theme switcher of a narrow window in the drawer alone`() = demo(width = 400) {
        // given
        val switcher = getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Switch to dark mode"))

        // then
        // none on the top app bar, where the menu button is the only one
        assertThat(switcher).isHidden()
        assertThat(locator("body > header").getByRole(AriaRole.BUTTON)).hasCount(1)

        // when
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Menu").setExact(true)).click()

        // then
        assertThat(locator("dialog").getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Switch to dark mode"))).isVisible()
    }

    @Test
    fun `should draw the ripple of the menu button of a narrow window as round as the button it is`() = demo(width = 400) {
        // given
        val menuButton = getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Menu").setExact(true))
        val box = menuButton.boundingBox()!!

        // when
        mouse().move(box.x + box.width / 2, box.y + box.height / 2)
        mouse().down()

        // then
        // the ripple is gone once it spread, so it is asked while the button is down
        val ripple = menuButton.locator(".ripple-js")
        val rippleBox = ripple.boundingBox()!!
        val radius = ripple.evaluate("element => getComputedStyle(element).borderRadius")
        val buttonRadius = menuButton.evaluate("element => getComputedStyle(element).borderRadius")
        mouse().move(box.x + 200, box.y + 400) // not a click of the button
        mouse().up()
        assert(kotlin.math.abs(rippleBox.x - box.x) <= 1)
        assert(kotlin.math.abs(rippleBox.y - box.y) <= 1)
        assert(kotlin.math.abs(rippleBox.width - box.width) <= 1)
        assert(kotlin.math.abs(rippleBox.height - box.height) <= 1)
        assert(radius == buttonRadius)
        assert(radius != "0px")
    }

    @Test
    fun `should draw an icon with the font of the icons in use`() = demo {
        // given
        // of a button, as an item of the rail gives its icon a padding
        val icon = getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Menu").setExact(true)).locator("i")

        // when
        val loaded = icon.evaluate(
            """
            async icon => {
                await document.fonts.ready;
                const family = getComputedStyle(icon).fontFamily.replaceAll('"', '');
                return [...document.fonts].some(font =>
                    font.status === 'loaded' && font.family.replaceAll('"', '') === family
                );
            }
            """
        )
        // the name of an icon becomes the glyph only by a ligature of the font: without it the text is as wide as its letters
        val box = icon.boundingBox()!!

        // then
        assert(loaded == true)
        assert(icon.textContent() == "menu")
        assert(box.width == box.height)
    }

    @Test
    fun `should have the modules of BeerCSS in the order BeerCSS has them, and the styles of a component after them`() = demo {
        // when
        // where a rule of each is among the rules of the page: of settings/dark, elements/dialog, elements/icon, elements/list
        // and elements/typography, the last module of BeerCSS, and of the tree, a style sheet of a component.
        // The scripts of the components import them in an order of their own
        @Suppress("UNCHECKED_CAST")
        val rules = evaluate(
            """
            () => {
                const selectors = [...document.styleSheets].flatMap(sheet => [...sheet.cssRules]).map(rule => rule.selectorText);
                return [
                    ...['body.dark', 'dialog', 'i.tiny', '.list', '.h1, h1'].map(selector => selectors.indexOf(selector)),
                    // whatever the minifier merged it with
                    selectors.findIndex(selector => selector?.includes('.x-ui-tree-'))
                ];
            }
            """
        ) as List<Int>

        // then
        assert(rules.all { it >= 0 })
        assert(rules == rules.sorted())
    }

    @Test
    fun `should lead with the rail of a wide window without loading a page again`() = demo(width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        evaluate("window.loadedOnce = true")

        // the top app bar, titling the screen
        val title = getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)

        // then
        assertThat(rail).isVisible()
        assertThat(title).hasText("Home")
        // the menu button is the one of the rail
        assertThat(getByRole(AriaRole.BANNER).getByRole(AriaRole.BUTTON)).isHidden()

        // when
        rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Features")).click()

        // then
        assertThat(title).hasText("Features")
        assertThat(this).hasURL("${server.url}/features")
        assertThat(this).hasTitle("Features — xemantic-ui demo")
        assert(evaluate("window.loadedOnce") == true)

        // when
        goBack()

        // then
        assertThat(title).hasText("Home")
        assert(evaluate("window.loadedOnce") == true)
    }

    @Test
    fun `should set the rail of a wide window apart from the page with the surface container color`() = demo(width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val background = "element => getComputedStyle(element).backgroundColor"

        // when
        val railColor = rail.evaluate(background)
        val pageColor = locator("body").evaluate(background)
        // what the browser makes of the color role, asked with an element of its own
        val surfaceContainer = evaluate(
            """
            () => {
                const probe = document.body.appendChild(document.createElement("div"));
                probe.style.backgroundColor = "var(--surface-container)";
                const color = getComputedStyle(probe).backgroundColor;
                probe.remove();
                return color;
            }
            """
        )

        // then
        assert(railColor == surfaceContainer)
        assert(railColor != pageColor)
    }

    @Test
    fun `should show the logo as the brand of the expanded rail in the color of its text`() = demo(width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val logo = rail.getByRole(AriaRole.IMG, Locator.GetByRoleOptions().setName("xemantic-ui demo"))

        // when
        rail.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Menu").setExact(true)).click()

        // then
        assertThat(logo).isVisible()
        val box = logo.boundingBox()!!
        // a line of letters, as wide to its height as the drawing is
        assert(box.height == 20.0)
        assert(box.width > 80.0)
        assert(box.width < 90.0)
        // the drawing was found, and cuts the logo out of the color of the text around it
        assert(logo.evaluate("element => getComputedStyle(element).maskImage").toString().contains(".svg"))
        assert(evaluate("fetch(getComputedStyle(document.querySelector('[role=img]')).maskImage.slice(5, -2)).then(response => response.ok)") == true)
        assert(
            logo.evaluate("element => getComputedStyle(element).backgroundColor") ==
                    logo.evaluate("element => getComputedStyle(element.parentElement).color")
        )
    }

    @Test
    fun `should expand the rail with its menu button and collapse it again`() = demo(width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val menuButton = rail.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Menu").setExact(true))
        val link = rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Features"))
        val brand = rail.getByRole(AriaRole.HEADING, Locator.GetByRoleOptions().setName("xemantic-ui demo"))
        val collapsed = rail.boundingBox()!!
        val collapsedButton = menuButton.boundingBox()!!

        // then
        assertThat(brand).isHidden()
        // the label below the icon
        assert(link.locator("span").boundingBox()!!.y > link.locator("i").boundingBox()!!.y + 20)
        // in the middle of the rail
        assert(collapsedButton.x + collapsedButton.width / 2 == collapsed.x + collapsed.width / 2)

        // when
        menuButton.click()

        // then
        assertThat(brand).isVisible()
        assertThat(menuButton).hasAttribute("aria-expanded", "true")
        val expanded = rail.boundingBox()!!
        assert(expanded.width > collapsed.width + 100)
        // the label next to the icon
        assert(link.locator("span").boundingBox()!!.x > link.locator("i").boundingBox()!!.x + 20)
        assert(brand.boundingBox()!!.x > menuButton.boundingBox()!!.x + 40)
        // the page makes room for the rail
        assert(getByRole(AriaRole.MAIN).boundingBox()!!.x >= expanded.x + expanded.width)

        // when
        menuButton.click()

        // then
        assertThat(brand).isHidden()
        assert(rail.boundingBox()!!.width == collapsed.width)
    }

    @Test
    fun `should lead with the drawer of a narrow window and dim the page behind it`() = demo(width = 400) {
        // given
        val drawer = locator("dialog")

        // then
        assertThat(getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))).isHidden()
        assertThat(drawer).isHidden()

        // when
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Menu").setExact(true)).click()

        // then
        assertThat(drawer).isVisible()
        waitForFunction(
            """
            () => {
                const backdrop = getComputedStyle(document.querySelector('dialog'), '::backdrop');
                const alpha = backdrop.backgroundColor.match(/[\d.]+/g).map(Number)[3] ?? 1;
                return backdrop.visibility === 'visible' && backdrop.opacity === '1' && alpha > 0;
            }
            """
        )

        // when
        drawer.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Features")).click()

        // then
        assertThat(drawer).isHidden()
        assertThat(getByRole(AriaRole.MAIN).getByRole(AriaRole.HEADING, Locator.GetByRoleOptions().setName("Time"))).isVisible() // a feature to choose
        assertThat(this).hasURL("${server.url}/features")
        assertThat(this).hasTitle("Features — xemantic-ui demo")
    }

    @Test
    fun `should head the drawer with the brand alone and close it with a click next to it`() = demo(width = 400) {
        // given
        val drawer = locator("dialog")
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Menu").setExact(true)).click()
        drawer.settle() // it slides in, and its boxes are measured below

        // then
        // no button closing it, as Material 3 has none: only the one switching the theme
        assertThat(drawer.getByRole(AriaRole.BUTTON)).hasCount(1)
        val logo = drawer.getByRole(AriaRole.IMG, Locator.GetByRoleOptions().setName("xemantic-ui demo"))
        val link = drawer.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Features"))
        // the headline starts where the icons of the items do: not their boxes, but what is drawn of them
        assert(logo.drawnFrom() == link.locator("i").drawnFrom())
        // and is as far from the top of the drawer as from the items below it
        val logoBox = logo.boundingBox()!!
        val first = drawer.getByRole(AriaRole.LINK).first().boundingBox()!!
        assert(logoBox.y - drawer.boundingBox()!!.y == first.y - (logoBox.y + logoBox.height))

        // when
        val drawerBox = drawer.boundingBox()!!
        mouse().click(drawerBox.x + drawerBox.width + 20, 300.0)

        // then
        assertThat(drawer).isHidden()
        assertThat(this).hasURL("${server.url}/")
    }

    @Test
    fun `should switch the theme with the last item of the drawer of a narrow window`() = demo(width = 400) {
        // given
        val drawer = locator("dialog")
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Menu").setExact(true)).click()
        drawer.settle() // it slides in, and its boxes are measured below
        // called by what it does, not by the name of the theme it shows
        val item = drawer.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Switch to dark mode"))

        // then
        assertThat(item).isVisible()
        // an item like a destination, right below the last one
        val itemBox = item.boundingBox()!!
        val linkBox = drawer.getByRole(AriaRole.LINK).last().boundingBox()!!
        assert(itemBox.x == linkBox.x)
        assert(itemBox.width == linkBox.width)
        assert(itemBox.height == linkBox.height)
        assert(itemBox.y == linkBox.y + linkBox.height)
        // the icon, and the name of the theme next to it
        val iconBox = item.locator("i").boundingBox()!!
        val labelBox = item.getByText("Dark mode").boundingBox()!!
        assert(iconBox.width == 24.0) // drawn by the font, not spelled out
        assert(labelBox.x > iconBox.x + iconBox.width)

        // when
        item.click()

        // then
        assertThat(drawer.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Switch to light mode"))).isVisible()
        assertThat(drawer.getByText("Light mode")).isVisible()
        assert(backgroundLightness() < 0.2)
    }

    @Test
    fun `should lead back from a feature to the features with the back arrow of the top app bar`() = demo(location = "/features/time") {
        // given
        val bar = getByRole(AriaRole.BANNER)
        val back = bar.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Back"))
        evaluate("window.loadedOnce = true")

        // then
        assertThat(bar.getByRole(AriaRole.HEADING)).hasText("Time")
        val backBox = back.boundingBox()!!
        val titleBox = bar.getByRole(AriaRole.HEADING).boundingBox()!!
        assert(back.locator("i").boundingBox()!!.width == 24.0) // drawn by the font, not spelled out
        assert(backBox.width == backBox.height) // a round button
        assert(titleBox.x > backBox.x + backBox.width)

        // when
        back.click()

        // then
        assertThat(bar.getByRole(AriaRole.HEADING)).hasText("Features")
        assertThat(this).hasURL("${server.url}/features")
        assertThat(back).isHidden() // nowhere to go back to from the top level
        assert(evaluate("window.loadedOnce") == true)
    }

    @Test
    fun `should keep the top app bar at the top while the screen scrolls and color it as the rail then`() = demo(location = "/features/time", width = 1280) {
        // given
        val bar = getByRole(AriaRole.BANNER)
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val background = "element => getComputedStyle(element).backgroundColor"
        // a screen longer than the window, whatever it shows
        evaluate("document.querySelector('main').style.minHeight = '3000px'")

        // then
        // of the color of the page while nothing is scrolled below it
        assert(bar.evaluate(background) == locator("body").evaluate(background))
        assert(bar.evaluate(background) != rail.evaluate(background))

        // when
        mouse().wheel(0.0, 1000.0)
        waitForFunction("() => window.scrollY > 0")

        // then
        val barBox = bar.boundingBox()!!
        val railBox = rail.boundingBox()!!
        assert(barBox.y == 0.0)
        assert(barBox.x == railBox.x + railBox.width) // next to the rail, not above it
        assert(bar.evaluate(background) == rail.evaluate(background)) // set apart from what scrolls below it
        assertThat(bar.getByRole(AriaRole.HEADING)).isVisible()
    }

    @Test
    fun `should title the top app bar of a narrow window and show the back arrow instead of the menu button at a feature`() = demo(width = 400) {
        // given
        // not the banner: the drawer has one of its own, still there to a screen reader while it slides out
        val bar = locator("body > header")
        val menuButton = bar.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Menu").setExact(true))
        val back = bar.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Back"))

        // then
        // the screen, not the brand, which is on top of the drawer
        assertThat(bar.getByRole(AriaRole.HEADING)).hasText("Home")
        assertThat(back).isHidden()
        val menuBox = menuButton.boundingBox()!!

        // when
        menuButton.click()
        locator("dialog").getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Features")).click()
        getByRole(AriaRole.MAIN).getByRole(AriaRole.HEADING, Locator.GetByRoleOptions().setName("Theme")).click() // the title of its card

        // then
        assertThat(bar.getByRole(AriaRole.HEADING)).hasText("Theme")
        assertThat(menuButton).isHidden()
        val backBox = back.boundingBox()!!
        assert(backBox.x == menuBox.x) // where the menu button was
        assert(backBox.y == menuBox.y)
        assert(backBox.width == menuBox.width)
        // the arrow alone, the theme being switched in the drawer
        assertThat(bar.getByRole(AriaRole.BUTTON)).hasCount(0)

        // when
        back.click()

        // then
        assertThat(bar.getByRole(AriaRole.HEADING)).hasText("Features")
        assertThat(menuButton).isVisible()
        assertThat(this).hasURL("${server.url}/features")
    }

    @Test
    fun `should move the screen of a feature in from the right and fade in the one of a section`() = demo(location = "/features") {
        // given
        // the animation of the screen shown, and where it starts to come in from: over by the time it is asked for,
        // so what the browser computed for it is asked, not where the screen is
        val startOfPage = """
            () => {
                const style = getComputedStyle(document.querySelector('main > div'));
                return style.animationName + ' from ' + style.getPropertyValue('--_transform').trim();
            }
        """
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))

        // when
        getByRole(AriaRole.MAIN).getByRole(AriaRole.HEADING, Locator.GetByRoleOptions().setName("Time")).click() // the title of its card
        assertThat(getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)).hasText("Time")
        val forward = evaluate(startOfPage)
        getByRole(AriaRole.BANNER).getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Back")).click()
        assertThat(getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)).hasText("Features")
        val backward = evaluate(startOfPage)
        rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Home")).click()
        assertThat(getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)).hasText("Home")
        val topLevel = evaluate(startOfPage)

        // then
        // the animation of a BeerCSS page, fading in, from where the screen is, or from next to it, as minified
        assert(forward == "to-page from translate(4rem)")
        assert(backward == "to-page from translate(-4rem)")
        assert(topLevel == "to-page from translate(0)")
    }

    @Test
    fun `should show the features as cards in two columns in a wide window`() = demo(location = "/features", width = 1280) {
        // given
        val cards = getByRole(AriaRole.MAIN).getByRole(AriaRole.LINK)

        // when
        getByRole(AriaRole.MAIN).settle() // the screen moves in, and the boxes of its cards are measured below
        val time = cards.nth(0).boundingBox()!!
        val navigation = cards.nth(1).boundingBox()!!
        val theme = cards.nth(2).boundingBox()!!

        // then
        assertThat(cards).hasCount(6)
        // two cards next to each other, as high as the higher of them, and the next one below
        assert(navigation.y == time.y)
        assert(navigation.x > time.x + time.width)
        assert(navigation.width == time.width)
        assert(navigation.height == time.height)
        assert(theme.x == time.x)
        assert(theme.y > time.y + time.height)
    }

    @Test
    fun `should show the features as cards in a single column in a narrow window`() = demo(location = "/features", width = 400) {
        // given
        val cards = getByRole(AriaRole.MAIN).getByRole(AriaRole.LINK)

        // when
        getByRole(AriaRole.MAIN).settle() // the screen moves in, and the boxes of its cards are measured below
        val time = cards.nth(0).boundingBox()!!
        val navigation = cards.nth(1).boundingBox()!!

        // then
        assert(time.width > 300) // as wide as the window, but for the margins
        assert(navigation.x == time.x)
        assert(navigation.width == time.width)
        assert(navigation.y > time.y + time.height)
    }

    @Test
    fun `should draw the feature at the top of its card in the colors of the theme`() = demo(location = "/features") {
        // given
        val card = getByRole(AriaRole.MAIN).getByRole(AriaRole.LINK).filter(
            Locator.FilterOptions().setHas(getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Time")))
        )
        val illustration = card.locator("> :first-child")
        // the drawing is a mask of what is before the content of the illustration
        val drawn = "element => getComputedStyle(element, '::before')"

        // when
        getByRole(AriaRole.MAIN).settle() // the screen moves in, and the boxes are measured below
        val cardBox = card.boundingBox()!!
        val box = illustration.boundingBox()!!
        val titleBox = card.getByRole(AriaRole.HEADING).boundingBox()!!
        val mask = illustration.evaluate("$drawn.maskImage").toString()
        val otherMask = getByRole(AriaRole.MAIN).getByRole(AriaRole.LINK).nth(1).locator("> :first-child")
            .evaluate("$drawn.maskImage").toString()
        val light = illustration.evaluate("$drawn.backgroundColor")
        val lightContainer = illustration.evaluate("element => getComputedStyle(element).backgroundColor")
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Switch to dark mode")).click()
        assertThat(getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Switch to light mode"))).isVisible()

        // then
        // from edge to edge of the card, within its border, at its top, as wide to its height as the drawing is
        assert(box.x - cardBox.x <= 1)
        assert(box.y - cardBox.y <= 1)
        assert(cardBox.width - box.width <= 2)
        assert(kotlin.math.abs(box.width / box.height - 16.0 / 9.0) < 0.01)
        assert(titleBox.y > box.y + box.height)
        // the drawing was found, another one than of the next feature
        assert(mask != otherMask)
        assert(evaluate("mask => fetch(mask.slice(5, -2)).then(response => response.ok)", mask) == true)
        // cut out of a color of the theme, on another one, both changing with the theme
        assert(light != lightContainer)
        assert(illustration.evaluate("$drawn.backgroundColor") != light)
        assert(illustration.evaluate("element => getComputedStyle(element).backgroundColor") != lightContainer)
    }

    @Test
    fun `should keep the sun dark on the light half and the moon light on the dark half of the theme drawing`() = demo(location = "/features") {
        // given
        val illustration = getByRole(AriaRole.MAIN).getByRole(AriaRole.LINK).filter(
            Locator.FilterOptions().setHas(getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Theme")))
        ).locator("> :first-child")
        getByRole(AriaRole.MAIN).settle() // the screen moves in, and the drawing is looked at below

        // when
        val light = illustration.drawn()
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Switch to dark mode")).click()
        assertThat(getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Switch to light mode"))).isVisible()
        val dark = illustration.drawn()

        // then
        listOf(light, dark).forEach { drawing ->
            // where the point of the 320 x 180 drawing is, however large it is drawn
            fun lightness(x: Int, y: Int) = lightness(drawing.getRGB(x * drawing.width / 320, y * drawing.height / 180))
            assert(lightness(98, 90) < lightness(50, 50)) // the sun, and the day around it
            assert(lightness(207, 98) > lightness(265, 50)) // the moon, and the night around it
            assert(lightness(50, 50) > lightness(265, 50)) // the day, and the night
        }
    }

    @Test
    fun `should lead to a feature wherever its card is clicked`() = demo(location = "/features") {
        // given
        val card = getByRole(AriaRole.MAIN).getByRole(AriaRole.LINK).filter(
            Locator.FilterOptions().setHas(getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Theme")))
        )

        // when
        card.locator("> :first-child").click() // the illustration, far from the title

        // then
        assertThat(getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)).hasText("Theme")
        assertThat(this).hasURL("${server.url}/features/theme")
    }

    @Test
    fun `should lead to a feature when Enter is pressed at its card`() = demo(location = "/features") {
        // given
        val card = getByRole(AriaRole.MAIN).getByRole(AriaRole.LINK).filter(
            Locator.FilterOptions().setHas(getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Theme")))
        )
        card.focus()

        // when
        keyboard().press("Enter")

        // then
        assertThat(getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)).hasText("Theme")
        assertThat(this).hasURL("${server.url}/features/theme")
    }

    @Test
    fun `should keep the ripple of an item of the collapsed rail within its icon`() = demo(location = "/features", width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val link = rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Home"))
        val icon = link.locator("i").boundingBox()!!

        // when
        // the label of the item, below its icon
        val box = link.boundingBox()!!
        mouse().move(box.x + box.width / 2, box.y + box.height - 4)
        mouse().down()

        // then
        // the ripple is gone once it spread, so it is measured while the button is down
        val ripple = link.locator(".ripple-js").boundingBox()!!
        mouse().move(box.x + 400, box.y) // not a click of the item
        mouse().up()
        assert(kotlin.math.abs(ripple.x - icon.x) <= 1)
        assert(kotlin.math.abs(ripple.y - icon.y) <= 1)
        assert(kotlin.math.abs(ripple.width - icon.width) <= 1)
        assert(kotlin.math.abs(ripple.height - icon.height) <= 1)
    }

    @Test
    fun `should tell an item of the collapsed rail the pointer is over by its icon alone`() = demo(location = "/features", width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val link = rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Home"))

        // when
        link.hover()

        // then
        // the layer of the ripple, of the link, as high and as round as the pill of its icon, not over the label
        val icon = link.locator("i").boundingBox()!!
        assert(link.evaluate("element => getComputedStyle(element, '::after').display") == "block")
        assert(link.evaluate("element => getComputedStyle(element, '::after').opacity") == "0.1")
        assert(link.evaluate("element => getComputedStyle(element, '::after').top") == "0px")
        assert(link.evaluate("element => getComputedStyle(element, '::after').height") == "${icon.height.toInt()}px")
        assert(link.evaluate("element => getComputedStyle(element, '::after').borderRadius") == "${icon.height.toInt()}px")
        // and no wave of BeerCSS next to it
        assert(link.evaluate("element => getComputedStyle(element.querySelector('i'), '::after').content") == "none")
    }

    @Test
    fun `should tell an item of the expanded rail the pointer is over as a whole`() = demo(location = "/features", width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val link = rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Home"))
        rail.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Menu")).click()
        rail.settle()

        // when
        link.hover()

        // then
        // the layer of the ripple, as round as the item
        assert(link.evaluate("element => getComputedStyle(element, '::after').display") == "block")
        assert(link.evaluate("element => getComputedStyle(element, '::after').opacity") == "0.1")
    }

    @Test
    fun `should draw the ripple of the theme switcher of the collapsed rail as round as the button it is`() = demo(location = "/features", width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val switcher = rail.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Switch to dark mode"))
        val box = switcher.boundingBox()!!

        // when
        mouse().move(box.x + box.width / 2, box.y + box.height / 2)
        mouse().down()

        // then
        // the ripple is gone once it spread, so it is asked while the button is down
        val ripple = switcher.locator(".ripple-js")
        val rippleBox = ripple.boundingBox()!!
        val radius = ripple.evaluate("element => getComputedStyle(element).borderRadius")
        val buttonRadius = switcher.evaluate("element => getComputedStyle(element).borderRadius")
        // the layer telling the pointer is over, of the ripple, and not taken away as the one of a destination is
        val layer = switcher.evaluate("element => getComputedStyle(element, '::after').display")
        mouse().move(box.x + 400, box.y) // not a click of the switcher
        mouse().up()
        assert(kotlin.math.abs(rippleBox.x - box.x) <= 1)
        assert(kotlin.math.abs(rippleBox.y - box.y) <= 1)
        assert(kotlin.math.abs(rippleBox.width - box.width) <= 1)
        assert(kotlin.math.abs(rippleBox.height - box.height) <= 1)
        assert(radius == buttonRadius)
        assert(radius != "0px")
        assert(layer == "block")
    }

    @Test
    fun `should tell the theme switcher of the expanded rail the pointer is over as a destination`() = demo(location = "/features", width = 1280) {
        // given
        val rail = getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
        val switcher = rail.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Switch to dark mode"))
        val layer = "element => getComputedStyle(element, '::after').opacity"
        rail.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Menu")).click()
        rail.settle()

        // when
        switcher.hover()

        // then
        val destination = rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Home"))
        assert(switcher.evaluate(layer) == "0.1")
        destination.hover()
        assert(destination.evaluate(layer) == "0.1")
    }

    @Test
    fun `should tell an item of the drawer the pointer is over, as round as it is`() = demo(location = "/features", width = 400) {
        // given
        val drawer = locator("dialog")
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Menu").setExact(true)).click()
        drawer.settle()
        val layer = "element => { const layer = getComputedStyle(element, '::after'); return layer.opacity + ' ' + (layer.borderRadius === getComputedStyle(element).borderRadius) }"

        // when
        val destination = drawer.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Home"))
        destination.hover()

        // then
        // the layer of the ripple, of the link, as the one of the theme switcher below the destinations is
        assert(destination.evaluate(layer) == "0.1 true")
        assert(destination.evaluate("element => getComputedStyle(element).borderRadius") != "0px")
        val switcher = drawer.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Switch to dark mode"))
        switcher.hover()
        assert(switcher.evaluate(layer) == "0.1 true")
    }

    @Test
    fun `should tell a card of a feature from the others while the pointer is over it`() = demo(location = "/features") {
        // given
        val cards = getByRole(AriaRole.MAIN).getByRole(AriaRole.LINK)
        // the layer over the card, of the ripple of BeerCSS, is what is after its content, there only while the pointer is
        val layer = "(element => getComputedStyle(element, '::after').content)"
        getByRole(AriaRole.MAIN).settle() // the screen moves in, and the box of the illustration is measured below
        val illustration = cards.nth(0).locator("> :first-child").boundingBox()!!

        // when
        // the middle of the illustration, far from the title
        mouse().move(illustration.x + illustration.width / 2, illustration.y + illustration.height / 2)

        // then
        waitForFunction("element => $layer(element) !== 'none'", cards.nth(0).elementHandle())
        assert(cards.nth(1).evaluate(layer) == "none")
    }

    @Test
    fun `should outline the card of a feature the keyboard is at`() = demo(location = "/features") {
        // given
        val cards = getByRole(AriaRole.MAIN).getByRole(AriaRole.LINK)
        val outline = "element => getComputedStyle(element).outlineStyle"
        cards.nth(0).focus()

        // when
        keyboard().press("Tab") // the keyboard, and no script, is what the browser shows the focus of for sure

        // then
        assertThat(cards.nth(1)).isFocused()
        assert(cards.nth(1).evaluate(outline) == "solid")
        assert(cards.nth(0).evaluate(outline) == "none")
    }

    @Test
    fun `should show the screen of the location the page is loaded at`() = demo(location = "/features/theme") {
        // then
        assertThat(getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)).hasText("Theme")
        // the destination the screen is nested below
        assertThat(
            getByRole(AriaRole.NAVIGATION, Page.GetByRoleOptions().setName("Main navigation"))
                .getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Features"))
        ).hasClass(Pattern.compile("\\bactive\\b"))
    }

    @Test
    fun `should show the screen of the navigation feature at its location`() = demo(location = "/features/navigation") {
        // then
        assertThat(getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)).hasText("Navigation")
        // the screen of the navigation itself, with the two forms of it
        assertThat(getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Medium and large windows"))).isVisible()
        // and not the one of another feature
        assertThat(getByRole(AriaRole.TABLE)).isHidden()
    }

    @Test
    fun `should show the colors of BeerCSS and its buttons in the colors of the theme`() = demo(
        location = "/features/beercss",
        colorScheme = ColorScheme.LIGHT
    ) {
        // given
        val background = "element => getComputedStyle(element).backgroundColor"
        val primary = getByRole(AriaRole.MAIN).getByRole(AriaRole.ARTICLE)
            .filter(Locator.FilterOptions().setHasText(Pattern.compile("^primary$")))
        val container = getByRole(AriaRole.MAIN).getByRole(AriaRole.ARTICLE)
            .filter(Locator.FilterOptions().setHasText(Pattern.compile("^primary-container$")))
        val button = getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("button").setExact(true))
        val outlined = getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("border").setExact(true))

        // when
        val light = primary.evaluate(background)
        val lightContainer = container.evaluate(background)
        val lightButton = button.evaluate(background)
        val lightOutlined = outlined.evaluate(background)
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Switch to dark mode")).click()
        assertThat(getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Switch to light mode"))).isVisible()

        // then
        assertThat(getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)).hasText("BeerCSS")
        assertThat(getByRole(AriaRole.MAIN).getByRole(AriaRole.ARTICLE)).hasCount(8)
        // settings/theme at work: a card is of the color it is named after, another one than of its container
        assert(light != lightContainer)
        // elements/button at work: a button is filled with the primary color, unless it is an outlined one
        assert(lightButton == light)
        assert(lightOutlined != light)
        // and all of them change with the theme
        assert(primary.evaluate(background) != light)
        assert(container.evaluate(background) != lightContainer)
        assert(button.evaluate(background) == primary.evaluate(background))
    }

    @Test
    fun `should unroll what is nested under a node of the tree when its label is clicked`() = demo(location = "/features/tree") {
        // given
        // the count of what is under the node follows its name, whether the node is open or not
        val label = getByText("Components (4)", Page.GetByTextOptions().setExact(true))
        // what is clicked: BeerCSS takes the pointer away from the label within it
        val summary = locator("summary").filter(Locator.FilterOptions().setHas(label))
        val nested = getByText("xemantic-ui-time", Page.GetByTextOptions().setExact(true))
        assertThat(label).isVisible() // under the root, expanded from the start
        assertThat(nested).isHidden()

        // when
        summary.click()

        // then
        assertThat(nested).isVisible()
        locator("main").settle() // it unrolls, and its boxes are measured below
        val labelBox = label.boundingBox()!!
        val nestedBox = nested.boundingBox()!!
        assert(nestedBox.y > labelBox.y)
        // the style sheet of the tree at work: what is nested starts further, by the marker and the gap after it
        assert(nestedBox.x == labelBox.x + 24.0)

        // when
        summary.click()

        // then
        assertThat(nested).isHidden()
    }

    @Test
    fun `should expand all the nodes of the tree with the action of its root`() = demo(location = "/features/tree") {
        // given
        val nested = getByText("xemantic-ui-router", Page.GetByTextOptions().setExact(true))
        val deepest = getByText("Follows the links")
        // a button of only an icon, called by its label
        val action = getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Expand all"))
        val box = action.boundingBox()!!
        val iconBox = action.locator("i").boundingBox()!!
        assertThat(nested).isHidden()

        // when
        action.click()

        // then
        assert(box.width == box.height) // round, not as wide as a text
        assert(box.width <= 40)
        assert(iconBox.width == iconBox.height) // drawn by the font, not spelled out
        assertThat(nested).isVisible()
        assertThat(deepest).isVisible() // what is under a node of the third level
        // with nothing left to expand, the action is the other one
        assertThat(getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Collapse all"))).isVisible()
        assertThat(action).isHidden()
    }

    @Test
    fun `should collapse all the nodes of the tree with the other action of its root`() = demo(location = "/features/tree") {
        // given
        val group = getByText("Tools (2)", Page.GetByTextOptions().setExact(true))
        val nested = getByText("xemantic-ui-router", Page.GetByTextOptions().setExact(true))
        val deepest = getByText("Follows the links")
        val expandAll = getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Expand all"))
        val collapseAll = getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Collapse all"))
        assertThat(collapseAll).isHidden() // offered in place of the other one, never next to it
        expandAll.click()
        assertThat(deepest).isVisible()

        // when
        collapseAll.click()

        // then
        assertThat(nested).isHidden()
        assertThat(group).isVisible() // the root itself stays open
        assertThat(expandAll).isVisible()
        assertThat(collapseAll).isHidden()

        // when
        locator("summary").filter(Locator.FilterOptions().setHas(group)).click()

        // then
        assertThat(nested).isVisible()
        assertThat(deepest).isHidden() // collapsed as well, not only hidden by what it is under
    }

    @Test
    fun `should offer to expand all the nodes of the tree again once one of them is collapsed`() = demo(location = "/features/tree") {
        // given
        val expandAll = getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Expand all"))
        val collapseAll = getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Collapse all"))
        expandAll.click()
        assertThat(collapseAll).isVisible()

        // when
        locator("[data-name=xemantic-ui-time] > summary").click()

        // then
        assertThat(expandAll).isVisible()
        assertThat(collapseAll).isHidden()
    }

    @Test
    fun `should render the Markdown of a node of the tree until its action asks for the raw text`() = demo(location = "/features/tree") {
        // given
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Expand all")).click()
        val node = locator("[data-name=xemantic-ui-time]")
        val emphasized = node.getByText("time zone of the user", Locator.GetByTextOptions().setExact(true))
        val marks = node.getByText("**time zone of the user**")
        val weight = "element => Number(getComputedStyle(element).fontWeight)"
        // a chip, called the same whether chosen or not, and telling which of the two it is
        val raw = node.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Raw"))
        val background = "element => getComputedStyle(element).backgroundColor"
        val chosen = node.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Raw").setPressed(true))
        val notChosen = raw.evaluate(background)

        // then
        assertThat(chosen).isHidden()
        assertThat(emphasized).isVisible()
        assertThat(marks).isHidden()
        assert((emphasized.evaluate(weight) as Number).toInt() >= 700) // emphasized, not marked to be

        // when
        raw.click()

        // then
        assertThat(chosen).isVisible()
        assertThat(marks).isVisible() // as it was written
        assert((marks.evaluate(weight) as Number).toInt() < 700)
        assert(raw.evaluate(background) != notChosen) // filled while chosen

        // when
        raw.click()

        // then
        assertThat(chosen).isHidden()
        assertThat(emphasized).isVisible()
        assertThat(marks).isHidden()
    }

    @Test
    fun `should offer the action of a node of the tree only while the node is expanded`() = demo(location = "/features/tree") {
        // given
        getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Expand all")).click()
        val node = locator("[data-name=xemantic-ui-time]")
        val action = node.getByRole(AriaRole.BUTTON, Locator.GetByRoleOptions().setName("Raw"))
        assertThat(action).isVisible()

        // when
        node.locator("summary").click()

        // then
        assertThat(action).isHidden()
    }

    @Test
    fun `should render an illustration of each feature with Filament loaded only once its screen is shown`() = demo(location = "/features") {
        // given
        val loaded = mutableListOf<String>()
        onRequest { loaded += it.url() }
        reload()
        assertThat(getByRole(AriaRole.LINK, Page.GetByRoleOptions().setName("Filament"))).isVisible()
        val loadedBefore = loaded.filter { "filament-kmp" in it }

        // when
        getByRole(AriaRole.LINK, Page.GetByRoleOptions().setName("Filament")).click()

        // then
        listOf("BeerCSS", "Navigation", "Theme", "Tree", "Time", "Filament", "Locomotive").forEach { feature ->
            val card = locator("article").filter(
                Locator.FilterOptions().setHas(getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName(feature).setExact(true)))
            )
            val illustration = card.locator("canvas")
            // one scrolled out of the window is not rendered
            illustration.scrollIntoViewIfNeeded()
            // empty until Filament is loaded, and the shaders are compiled
            var drawing: BufferedImage
            var points: Int
            val deadline = System.nanoTime() + 30_000_000_000
            do {
                waitForTimeout(100.0)
                drawing = ImageIO.read(ByteArrayInputStream(illustration.screenshot()))
                val nothing = lightness(drawing.getRGB(2, 2))
                points = (0 until drawing.width step 4).sumOf { x ->
                    (0 until drawing.height step 4).count { y -> abs(lightness(drawing.getRGB(x, y)) - nothing) > 0.1 }
                }
            } while (points < 500 && System.nanoTime() < deadline)
            assert(points >= 500) { "Nothing is drawn of $feature" }
            // the sky is seen where there is nothing of the model, and not the card, which is all there is right below the canvas
            val behind = ImageIO.read(ByteArrayInputStream(card.screenshot())).let { it.getRGB(it.width / 2, it.height - 4) }
            val top = drawing.getRGB(drawing.width / 2, 2)
            val bottom = drawing.getRGB(drawing.width / 2, drawing.height - 3)
            assert(abs(lightness(top) - lightness(behind)) > 0.1)
            // the land below it is darker
            assert(lightness(top) - lightness(bottom) > 0.1)
        }
        assert(loadedBefore.isEmpty())
        assert(loaded.count { it.endsWith("/xemantic-ui-filament/filament-kmp.wasm") } == 1)
    }

    @Test
    fun `should have the clouds of the illustrations moving unless less motion is asked for`() = demo(location = "/features/filament") {
        // given
        val illustration = locator("article canvas").first()
        // how much the sky above the model changes within a few seconds, on average, from 0 to 1
        fun change(): Double {
            fun sky() = ImageIO.read(ByteArrayInputStream(illustration.screenshot())).let { drawing ->
                // on average over each piece of it: Filament dithers each frame another way, so each pixel changes all the time
                (32..drawing.width - 64 step 32).map { left ->
                    (left until left + 32).flatMap { x -> (4 until 36).map { y -> lightness(drawing.getRGB(x, y)) } }.average()
                }
            }
            // the card alone is all of a single color, until the shaders are compiled
            val deadline = System.nanoTime() + 30_000_000_000
            while (sky().let { it.max() - it.min() } < 0.02 && System.nanoTime() < deadline) waitForTimeout(100.0)
            val before = sky()
            waitForTimeout(3000.0)
            return sky().zip(before) { now, then -> abs(now - then) }.average()
        }

        // when
        val moving = change()
        emulateMedia(Page.EmulateMediaOptions().setReducedMotion(ReducedMotion.REDUCE))
        reload()
        val still = change()

        // then
        assert(moving > 0.005)
        assert(still < 0.001)
    }

    @Test
    fun `should have the light bulb shining on what is around it until it is screwed out`() = demo(location = "/features/filament") {
        // given
        val illustration = locator("article").filter(
            Locator.FilterOptions().setHas(getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Filament").setExact(true)))
        ).locator("canvas")
        // how much redder than blue the foot of the lamp is, left of the socket: the light of the bulb is a warm one
        fun warmth(): Double {
            val drawing = ImageIO.read(ByteArrayInputStream(illustration.screenshot()))
            return (-20..-5).flatMap { x ->
                (83..90).map { y ->
                    val color = Color(drawing.getRGB(drawing.width / 2 + drawing.height * x / 100, drawing.height * y / 100))
                    (color.red - color.blue) / 255.0
                }
            }.average()
        }

        // when
        // its time begins once it is seen, and the bulb is there for 6 seconds
        illustration.scrollIntoViewIfNeeded()
        waitForTimeout(3500.0)
        val warmths = List(10) {
            waitForTimeout(400.0)
            warmth()
        }

        // then
        // gone at once, while the lamp is only slowly seen from another side
        // the bulb may be going out while one of them is taken, so each is compared with the one after the next:
        // three of these differences may have some of the drop, and one of them has all of it
        val drops = warmths.zip(warmths.drop(2)) { before, after -> before - after }.sortedDescending()
        assert(drops.first() > 0.03)
        assert(drops.first() > 2 * drops[3])
    }

    @Test
    fun `should render the illustrations of all the features in a single scene at the top of home`() = demo {
        // given
        val scene = locator("main canvas")
        val introduction = getByText("xemantic-ui is a set of Kotlin multiplatform components")

        // when
        // of a single color until Filament is loaded, and the shaders are compiled
        var lights: List<Double>
        var edges: List<Double>
        val deadline = System.nanoTime() + 30_000_000_000
        do {
            waitForTimeout(100.0)
            val drawing = ImageIO.read(ByteArrayInputStream(scene.screenshot()))
            lights = (8 until drawing.width - 8 step 8).flatMap { x ->
                (8 until drawing.height - 8 step 8).map { y -> lightness(drawing.getRGB(x, y)) }
            }
            // nothing stands at the upper edge: only the grid, or a sky, is there
            edges = (40 until drawing.width - 40).map { x -> lightness(drawing.getRGB(x, 4)) }
        } while (lights.max() - lights.min() < 0.5 && System.nanoTime() < deadline)

        // then
        assertThat(scene).hasCount(1)
        assert(lights.max() - lights.min() >= 0.5)
        // the lines of the grid go on to the very edge, and there is no sky
        assert(edges.max() - edges.min() > 0.1)
        val box = scene.boundingBox()!!
        assert(abs(box.width / box.height - 2) < 0.02)
        assert(box.y + box.height <= introduction.boundingBox()!!.y)
    }

    @Test
    fun `should call to open the repository of xemantic-ui with a big button at home`() = demo {
        // given
        val callToAction = getByRole(AriaRole.LINK, Page.GetByRoleOptions().setName("Open on GitHub"))
        val introduction = getByText("xemantic-ui is a set of Kotlin multiplatform components")

        // when
        val box = callToAction.boundingBox()!!
        val introductionBox = introduction.boundingBox()!!
        val iconBox = callToAction.locator("i").boundingBox()!!
        val alpha = (callToAction.evaluate(
            "link => getComputedStyle(link).backgroundColor.match(/[\\d.]+/g).map(Number)[3] ?? 1"
        ) as Number).toDouble()

        // then
        assertThat(callToAction).hasAttribute("href", "https://github.com/xemantic/xemantic-ui")
        assert(callToAction.getAttribute("target") == null) // where it opens is up to the visitor
        assert(box.height >= 56) // the biggest button of BeerCSS, not a link within a text
        assert(alpha == 1.0) // filled
        assert(box.y >= introductionBox.y + introductionBox.height) // below the introduction
        assert(iconBox.width == 24.0) // drawn by the font, not spelled out
    }

    @Test
    fun `should introduce xemantic-ui in the language of the browser`() = demo(locale = "pl-PL") {
        // then
        assertThat(getByText("xemantic-ui to zestaw wieloplatformowych komponentów Kotlina")).isVisible()
        assertThat(getByRole(AriaRole.LINK, Page.GetByRoleOptions().setName("Otwórz na GitHubie"))).isVisible()
    }

    @Test
    fun `should offer the languages at the settings, each calling itself, one below another`() = demo(location = "/settings") {
        // given
        val languages = getByRole(AriaRole.RADIOGROUP, Page.GetByRoleOptions().setName("Language"))
        val english = languages.getByRole(AriaRole.RADIO, Locator.GetByRoleOptions().setName("English"))


        // when
        val boxes = listOf("English", "Deutsch", "Polski").map { languages.getByText(it).boundingBox()!! }
        // the circle of a radio button is what BeerCSS writes before its label, as the name of an icon
        val circle = (languages.getByText("English").evaluate(
            "label => parseFloat(getComputedStyle(label, '::before').width)"
        ) as Number).toDouble()

        // then
        assertThat(getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)).hasText("Settings")
        assertThat(this).hasTitle("Settings — xemantic-ui demo")
        assertThat(languages.getByRole(AriaRole.RADIO)).hasCount(3)
        // the language of the browser is the one chosen
        assertThat(english).isChecked()
        assert(boxes.all { it.x == boxes.first().x })
        assert(boxes[1].y >= boxes[0].y + boxes[0].height)
        assert(boxes[2].y >= boxes[1].y + boxes[1].height)
        assert(circle == 24.0) // drawn by the font, not spelled out
    }

    @Test
    fun `should start again in the language chosen at the settings and in it when loaded the next time`() = demo(location = "/settings") {
        // given
        val title = getByRole(AriaRole.BANNER).getByRole(AriaRole.HEADING)
        val rail = getByRole(AriaRole.NAVIGATION).first()

        // when
        getByText("Polski").click()

        // then
        // all there is in the language chosen, where the user chose it
        assertThat(title).hasText("Ustawienia")
        assertThat(this).hasURL("${server.url}/settings")
        assertThat(this).hasTitle("Ustawienia — xemantic-ui demo")
        assertThat(rail.getByRole(AriaRole.LINK, Locator.GetByRoleOptions().setName("Funkcje"))).isVisible()
        assertThat(getByRole(AriaRole.RADIOGROUP, Page.GetByRoleOptions().setName("Język")).getByRole(AriaRole.RADIO, Locator.GetByRoleOptions().setName("Polski"))).isChecked()
        assertThat(locator("html")).hasAttribute("lang", "pl")

        // when
        navigate(server.url)

        // then
        assertThat(getByText("xemantic-ui to zestaw wieloplatformowych komponentów Kotlina")).isVisible()
    }

    @Test
    fun `should give its tab an icon which is a drawing`() = demo {
        // when
        val icon = locator("link[rel=icon][type='image/svg+xml']")

        // then
        // from the root, as the page is served at every location
        assert(icon.getAttribute("href") == "/favicon.svg")
        // index.html is served where there is no file, so the type tells that the drawing is there
        assert(icon.evaluate("link => fetch(link.href).then(response => response.headers.get('Content-Type'))") == "image/svg+xml")
    }

    @Test
    fun `should give its tab an icon to a browser knowing no drawing`() = demo {
        // when
        val icon = locator("link[rel=icon][sizes]")

        // then
        // where it is asked for by what does not read the page at all
        assert(icon.getAttribute("href") == "/favicon.ico")
        // the size named, so that a browser knowing drawings does not prefer it to the drawing
        assert(icon.getAttribute("sizes") == "32x32")
        assert(icon.evaluate(IMAGE_SIZE) == "32x32")
    }

    @Test
    fun `should give the home screen of an iPhone an icon`() = demo {
        // when
        val icon = locator("link[rel=apple-touch-icon]")

        // then
        assert(icon.getAttribute("href") == "/apple-touch-icon.png")
        assert(icon.evaluate(IMAGE_SIZE) == "180x180")
    }

    /**
     * Opens the demo in a browser of its own, where nothing was chosen yet: in English, whatever the machine speaks,
     * unless another [locale] is asked for.
     */
    private fun <T> demo(
        location: String = "/",
        locale: String = "en-US",
        colorScheme: ColorScheme = ColorScheme.LIGHT,
        width: Int = 1280,
        block: Page.() -> T
    ): T = browser.newContext(
        Browser.NewContextOptions()
            .setLocale(locale)
            .setColorScheme(colorScheme)
            .setViewportSize(width, 800)
    ).use { context ->
        val page = context.newPage()
        page.navigate(server.url + location)
        page.block()
    }

}

/**
 * Waits until nothing moves within the element anymore: what slides in is visible at once,
 * and a box measured on its way is somewhere else with each measurement.
 */
private fun Locator.settle() {
    evaluate("element => Promise.all(element.getAnimations({ subtree: true }).map(animation => animation.finished))")
}

/**
 * What the browser drew of an illustration: no picture to compare it with, but the colors at some points of it are asked for.
 *
 * The drawing is a mask, which the browser loads on its own time, drawing nothing of the illustration until then:
 * it is waited for, and for the frames drawing it.
 */
private fun Locator.drawn(): BufferedImage {
    evaluate(
        """
        async element => {
            const mask = new Image();
            mask.src = getComputedStyle(element, '::before').maskImage.slice(5, -2);
            await mask.decode();
            await new Promise(drawn => requestAnimationFrame(() => requestAnimationFrame(drawn)));
        }
        """
    )
    return ImageIO.read(ByteArrayInputStream(screenshot()))
}

/**
 * How light the color is, from 0 of black to 1 of white.
 */
/**
 * Where on the page, from the left, the first of an element is drawn: a logo fills its box,
 * while the glyph of an icon starts some pixels within it, so the boxes in line are not the drawings in line.
 *
 * The drawing is a mask, or a glyph of a font, which the browser loads on its own time: both are waited for.
 */
private fun Locator.drawnFrom(): Double {
    evaluate(
        """
        async element => {
            const mask = getComputedStyle(element).maskImage;
            if (mask.startsWith('url(')) {
                const image = new Image();
                image.src = mask.slice(5, -2);
                await image.decode();
            }
            await document.fonts.ready;
            await new Promise(drawn => requestAnimationFrame(() => requestAnimationFrame(drawn)));
        }
        """
    )
    val drawing = ImageIO.read(ByteArrayInputStream(screenshot()))
    val background = lightness(drawing.getRGB(0, 0))
    val column = (0 until drawing.width).first { x ->
        (0 until drawing.height).any { y -> abs(lightness(drawing.getRGB(x, y)) - background) > 0.3 }
    }
    return boundingBox()!!.x + column * boundingBox()!!.width / drawing.width
}

private fun lightness(rgb: Int): Double =
    (0.2126 * (rgb shr 16 and 0xff) + 0.7152 * (rgb shr 8 and 0xff) + 0.0722 * (rgb and 0xff)) / 255

/**
 * How light the page is, from 0 of black to 1 of white: the background the browser computed for the body.
 */
private fun Page.backgroundLightness(): Double = (evaluate(
    """
    () => {
        const [red, green, blue] = getComputedStyle(document.body).backgroundColor.match(/[\d.]+/g).map(Number);
        return (0.2126 * red + 0.7152 * green + 0.0722 * blue) / 255;
    }
    """
) as Number).toDouble()

/**
 * The size of the image a link leads to, as `32x32`, once the browser decoded it:
 * `index.html`, served where there is no file, is no image, and fails here.
 */
private const val IMAGE_SIZE = """
    async link => {
        const image = new Image();
        image.src = link.href;
        await image.decode();
        return image.naturalWidth + 'x' + image.naturalHeight;
    }
"""
