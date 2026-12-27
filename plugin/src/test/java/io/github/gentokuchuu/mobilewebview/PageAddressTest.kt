package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PageAddressTest {
    private val address = PageAddress.of("res://game/page/index.html")!!
    private val site = "https://${PageAddress.HOST}"

    @Test
    fun gamePathBecomesWebUrl() = assertEquals("$site/game/page/index.html", address.webUrl)

    @Test
    fun spacesAndAccentsAreEncoded() {
        val page = PageAddress.of("res://trang/Trận đấu.html")!!
        assertEquals("trang/Trận đấu.html", page.filePathOf(page.webUrl))
        assertFalse(page.webUrl.contains(' '))
    }

    @Test
    fun onlyFilesOfTheGameCanBeOpened() {
        assertNull(PageAddress.of("https://example.com/index.html"))
        assertNull(PageAddress.of("file:///sdcard/index.html"))
        assertNull(PageAddress.of("res://"))
        assertNull(PageAddress.of(""))
    }

    @Test
    fun capitalLettersAreKept() =
        assertEquals("game/page/A/Big.PNG", address.filePathOf("$site/game/page/A/Big.PNG"))

    @Test
    fun queryAndFragmentAreIgnored() =
        assertEquals("game/page/a.js", address.filePathOf("$site/game/page/a.js?v=1#top"))

    @Test
    fun lettersThatBrowsersSendUnchangedAreAccepted() {
        assertEquals("game/page/a[1]|{2}.png", address.filePathOf("$site/game/page/a[1]|{2}.png"))
        assertEquals("game/page/a.json", address.filePathOf("""$site/game/page/a.json?q={"a":[1|2]}"""))
        assertEquals("game/page/100%.txt", address.filePathOf("$site/game/page/100%25.txt"))
        assertEquals("game/page/a+b.txt", address.filePathOf("$site/game/page/a+b.txt"))
        assertTrue(address.isInsideGame("$site/game/page/a[1].html"))
    }

    @Test
    fun brokenPercentCodesAreRefused() {
        assertNull(address.filePathOf("$site/game/page/100%.txt"))
        assertNull(address.filePathOf("$site/game/page/%zz.txt"))
        assertNull(address.filePathOf("$site/game/page/%-1.txt"))
    }

    @Test
    fun filesOutsideThePageFolderAreRefused() {
        assertNull(address.filePathOf("$site/project.binary"))
        assertNull(address.filePathOf("$site/game/pages/a.js"))
        assertNull(address.filePathOf("$site/game/page/../secret.json"))
        assertNull(address.filePathOf("$site/game/page/%2e%2e/secret.json"))
        assertNull(address.filePathOf("$site/game/page/..%2fsecret.json"))
        assertNull(address.filePathOf("$site?/game/page/a.js"))
    }

    @Test
    fun mainPageCanOnlyMoveInsideTheGame() {
        assertTrue(address.mayOpen("$site/game/page/next.html", isMainFrame = true))
        assertFalse(address.mayOpen("https://example.com/", isMainFrame = true))
        assertFalse(address.mayOpen("blob:$site/1234", isMainFrame = true))
        assertFalse(address.mayOpen("data:text/html,hello", isMainFrame = true))
        assertFalse(address.mayOpen("intent://example", isMainFrame = true))
    }

    @Test
    fun framesCanShowWhatThePageMadeButNoOtherSite() {
        assertTrue(address.mayOpen("$site/game/page/part.html", isMainFrame = false))
        assertTrue(address.mayOpen("blob:$site/1234", isMainFrame = false))
        assertTrue(address.mayOpen("data:text/html,hello", isMainFrame = false))
        assertFalse(address.mayOpen("https://example.com/", isMainFrame = false))
        assertFalse(address.mayOpen("http://example.com/", isMainFrame = false))
    }

    @Test
    fun otherSitesAreNotInsideTheGame() {
        assertTrue(address.isInsideGame("$site/anything"))
        assertFalse(address.isInsideGame("http://${PageAddress.HOST}/game/page/a.js"))
        assertFalse(address.isInsideGame("https://${PageAddress.HOST}.example.com/a.js"))
        assertFalse(address.isInsideGame("https://${PageAddress.HOST}@example.com/a.js"))
        assertFalse(address.isInsideGame("https://${PageAddress.HOST}:8443/a.js"))
        assertFalse(address.isInsideGame("not a url"))
    }
}
