package com.fruscio.comicengine

/** Cuts a page taller than the screen into screenfuls, ending them in the gutters between the tiers where it can. */
internal object PageSlices {
    /** [blank] marks the uniform rows of the page, [view] is the screen height in rows. */
    fun of(blank: BooleanArray, view: Int): List<IntRange> {
        val h = blank.size
        val minGutter = (h / 700).coerceAtLeast(3) // real gutters can be 5 rows of 2460; thinner runs are noise
        val cuts = ArrayList<Int>() // middle row of each gutter
        var from = -1
        for (y in 0..h) {
            if (y < h && blank[y]) { if (from < 0) from = y; continue }
            if (from >= 0 && y - from >= minGutter) cuts.add((from + y) / 2)
            from = -1
        }
        val slices = ArrayList<IntRange>()
        var top = 0
        while (top + view < h) {
            val cut = cuts.lastOrNull { it > top + view * 2 / 5 && it <= top + view }
            // No gutter in reach (splash page, slanted panels): a full screen, then repeat a quarter of it.
            slices.add(top until (cut ?: (top + view)))
            top = cut ?: (top + view * 3 / 4).coerceAtMost(h - view)
        }
        slices.add(top until h)
        return slices
    }
}
