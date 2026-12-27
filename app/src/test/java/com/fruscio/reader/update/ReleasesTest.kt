package com.fruscio.reader.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleasesTest {
    @Test fun readsTheCodeOfANightlyApk() {
        assertEquals(100034, Releases.nightlyCode("Fruscio-nightly-100034.apk"))
        assertNull(Releases.nightlyCode("Fruscio-v1.2.1.apk"))
        assertNull(Releases.nightlyCode("Fruscio-nightly-100034.apk.sha256"))
    }

    @Test fun newerOnlyWhenTheNumbersAreBigger() {
        assertTrue(Releases.isNewer("v1.1.3", "1.1.1"))
        assertTrue(Releases.isNewer("v1.10.0", "1.9.9"))
        assertTrue(Releases.isNewer("v1.0.0", "0.1.0-alpha-3"))
        assertFalse(Releases.isNewer("v1.1.3", "1.1.3"))
        assertFalse(Releases.isNewer("v1.1", "1.1.0"))
        assertFalse(Releases.isNewer("v1.0.0", "1.1.0"))
        assertFalse(Releases.isNewer("nightly", "1.0.0"))
        // A nightly installed ("<last tag>-nightly.N"): its own tag is not offered back, the next one is.
        assertFalse(Releases.isNewer("v1.2.1", "1.2.1-nightly.34"))
        assertTrue(Releases.isNewer("v1.2.2", "1.2.1-nightly.34"))
    }
}
