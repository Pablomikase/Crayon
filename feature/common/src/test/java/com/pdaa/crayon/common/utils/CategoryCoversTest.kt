package com.pdaa.crayon.common.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryCoversTest {

    @Test
    fun `when category is animals, a bundled cover should be returned`() {
        assertNotNull(CategoryCovers.bundledCoverFor("animals"))
    }

    @Test
    fun `when category id has different casing, the same bundled cover should be returned`() {
        assertEquals(CategoryCovers.bundledCoverFor("animals"), CategoryCovers.bundledCoverFor("Animals"))
    }

    @Test
    fun `when category is downloaded only, no bundled cover should be returned`() {
        assertNull(CategoryCovers.bundledCoverFor("shapes"))
    }

    @Test
    fun `when category is unknown, no bundled cover should be returned`() {
        assertNull(CategoryCovers.bundledCoverFor("unknown"))
    }

    @Test
    fun `when the same category is asked twice, the same cover should be returned`() {
        assertEquals(CategoryCovers.bundledCoverFor("animals"), CategoryCovers.bundledCoverFor("animals"))
    }
}
