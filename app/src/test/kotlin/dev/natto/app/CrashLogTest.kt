package dev.natto.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class CrashLogTest {
    @Test
    fun writesReadsAndDismissesTheLastCrash() {
        val dir = Files.createTempDirectory("crash").toFile()
        assertNull(CrashLog.pending(dir))
        val e = IllegalStateException("outer", IllegalArgumentException("maxWidth(-3) must be >= than minWidth(0)"))
        CrashLog.write(dir, "Natto 0.1.0 (1), commit abc1234", "main", e)
        val text = CrashLog.pending(dir)!!
        assertTrue(text, text.startsWith("Natto 0.1.0 (1), commit abc1234\n"))
        assertTrue(text, text.contains("thread \"main\""))
        assertTrue(text, text.contains("java.lang.IllegalStateException: outer"))
        assertTrue(text, text.contains("Caused by: java.lang.IllegalArgumentException: maxWidth(-3)"))
        assertTrue(text, text.contains("at dev.natto.app.CrashLogTest"))
        CrashLog.dismiss(dir)
        assertNull(CrashLog.pending(dir))
        assertEquals(0, dir.listFiles()!!.size)
    }
}
