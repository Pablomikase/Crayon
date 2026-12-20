package com.pdaa.crayon.home

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryRowsTest {

    @Test
    fun `splits into two columns and pads the incomplete last row`() {
        assertEquals(
            listOf(listOf(1, 2), listOf(3, null)),
            categoryRows(listOf(1, 2, 3), columns = 2),
        )
    }

    @Test
    fun `splits into three columns and pads the incomplete last row`() {
        assertEquals(
            listOf(listOf(1, 2, 3), listOf(4, null, null)),
            categoryRows(listOf(1, 2, 3, 4), columns = 3),
        )
    }

    @Test
    fun `splits into four columns without padding a complete row`() {
        assertEquals(
            listOf(listOf(1, 2, 3, 4)),
            categoryRows(listOf(1, 2, 3, 4), columns = 4),
        )
    }

    @Test
    fun `returns no rows without categories`() {
        assertEquals(emptyList<List<Int?>>(), categoryRows(emptyList<Int>(), columns = 2))
    }
}
