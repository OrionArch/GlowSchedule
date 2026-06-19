package com.example.schday.theme

import androidx.compose.ui.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ColorTest {

    private val defaultFallback = Color(0xFFE8F0FE)

    @Test
    fun parseColorSafely_withHash_parsesToExpectedColor() {
        val result = parseColorSafely("#D1E8E2")
        assertEquals(Color(0xFFD1E8E2), result)
    }

    @Test
    fun parseColorSafely_withoutHash_parsesSameAsWithHash() {
        val withHash = parseColorSafely("#D1E8E2")
        val withoutHash = parseColorSafely("D1E8E2")
        assertEquals(withHash, withoutHash)
    }

    @Test
    fun parseColorSafely_garbage_returnsDefaultFallback() {
        val result = parseColorSafely("zzz")
        assertEquals(defaultFallback, result)
    }

    @Test
    fun parseColorSafely_emptyString_returnsDefaultFallback() {
        val result = parseColorSafely("")
        assertEquals(defaultFallback, result)
    }

    @Test
    fun parseColorSafely_invalidWithCustomFallback_returnsCustomFallback() {
        val customFallback = Color(0xFF112233)
        val result = parseColorSafely("not-a-color", fallback = customFallback)
        assertEquals(customFallback, result)
    }
}
