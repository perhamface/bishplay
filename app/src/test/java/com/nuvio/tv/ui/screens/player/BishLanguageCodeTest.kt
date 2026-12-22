package com.nuvio.tv.ui.screens.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BishLanguageCodeTest {

    @Test
    fun `shortens track languages`() {
        assertEquals("EN", bishLanguageCode("en"))
        assertEquals("EN", bishLanguageCode("eng"))
        assertEquals("EN", bishLanguageCode("en-GB"))
        assertEquals("FR", bishLanguageCode("fra"))
    }

    @Test
    fun `ignores missing languages`() {
        assertNull(bishLanguageCode(null))
        assertNull(bishLanguageCode("und"))
        assertNull(bishLanguageCode(" "))
    }
}
