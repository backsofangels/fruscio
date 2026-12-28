package com.fruscio.comicengine

import org.junit.Assert.assertEquals
import org.junit.Test

class PageSlicesTest {
    @Test
    fun endsScreensInTheGutters() {
        val blank = BooleanArray(1000) { it % 200 < 10 } // five tiers
        assertEquals(listOf(0 until 405, 405 until 805, 805 until 1000), PageSlices.of(blank, 450))
    }

    @Test
    fun overlapsWhenThereIsNoGutter() {
        assertEquals(listOf(0 until 400, 300 until 700, 600 until 1000), PageSlices.of(BooleanArray(1000), 400))
    }
}
