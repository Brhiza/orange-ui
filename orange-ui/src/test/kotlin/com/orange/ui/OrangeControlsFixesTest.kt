package com.orange.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeControlsFixesTest {

    @Test
    fun codePointCountMatchesTakeCodePointsForEmoji() {
        val sample = "😀🎉🚀中文"
        assertEquals(5, orangeCodePointCount(sample))
        assertEquals("😀🎉", sample.takeCodePoints(2))
        assertEquals(2, orangeCodePointCount(sample.takeCodePoints(2)))
        assertEquals(0, orangeCodePointCount(""))
    }

    @Test
    fun resolvePasswordKeyboardOptionsDefaultsOnlyWhenMaskedAndTextLike() {
        val maskedDefault = orangeResolvePasswordKeyboardOptions(
            isPassword = true,
            passwordVisible = false,
            provided = KeyboardOptions.Default,
        )
        assertEquals(KeyboardType.Password, maskedDefault.keyboardType)
        assertEquals(false, maskedDefault.autoCorrectEnabled)

        val maskedWithIme = orangeResolvePasswordKeyboardOptions(
            isPassword = true,
            passwordVisible = false,
            provided = KeyboardOptions(imeAction = ImeAction.Done),
        )
        assertEquals(KeyboardType.Password, maskedWithIme.keyboardType)
        assertEquals(ImeAction.Done, maskedWithIme.imeAction)
        assertEquals(false, maskedWithIme.autoCorrectEnabled)

        val customNumeric = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
        assertEquals(
            customNumeric,
            orangeResolvePasswordKeyboardOptions(
                isPassword = true,
                passwordVisible = false,
                provided = customNumeric,
            ),
        )

        val revealed = orangeResolvePasswordKeyboardOptions(
            isPassword = true,
            passwordVisible = true,
            provided = KeyboardOptions.Default,
        )
        assertEquals(KeyboardOptions.Default, revealed)
    }

    @Test
    fun resolveOtpKeyboardTypeAllowsSmsSuggestionsWhenUnmasked() {
        assertEquals(KeyboardType.Number, orangeResolveOtpKeyboardType(digitsOnly = true, masked = false))
        assertEquals(KeyboardType.NumberPassword, orangeResolveOtpKeyboardType(digitsOnly = true, masked = true))
        assertEquals(KeyboardType.Ascii, orangeResolveOtpKeyboardType(digitsOnly = false, masked = false))
    }

    @Test
    fun resolveInitialSwipeOffsetMatchesState() {
        assertEquals(0f, orangeResolveInitialSwipeOffset(initialRevealed = false, totalRevealPx = 220f), 1e-4f)
        assertEquals(-220f, orangeResolveInitialSwipeOffset(initialRevealed = true, totalRevealPx = 220f), 1e-4f)
        assertEquals(0f, orangeResolveInitialSwipeOffset(initialRevealed = true, totalRevealPx = 0f), 1e-4f)
        assertEquals(0f, orangeResolveInitialSwipeOffset(initialRevealed = true, totalRevealPx = Float.NaN), 1e-4f)
    }

    @Test
    fun countdownRemainingSecondsUsesCeilingMonotonicMath() {
        assertEquals(60, orangeCountdownRemainingSeconds(endTimeMillis = 60_000L, nowMillis = 0L))
        assertEquals(60, orangeCountdownRemainingSeconds(endTimeMillis = 60_000L, nowMillis = 1L))
        assertEquals(59, orangeCountdownRemainingSeconds(endTimeMillis = 60_000L, nowMillis = 1_000L))
        assertEquals(1, orangeCountdownRemainingSeconds(endTimeMillis = 60_000L, nowMillis = 59_500L))
        assertEquals(0, orangeCountdownRemainingSeconds(endTimeMillis = 60_000L, nowMillis = 60_000L))
        assertEquals(0, orangeCountdownRemainingSeconds(endTimeMillis = 60_000L, nowMillis = 65_000L))
    }

    @Test
    fun snapRatingProgressMatchesTouchRoundingContract() {
        assertEquals(0f, orangeSnapRatingProgress(0f, maxStars = 5, allowHalf = false), 1e-4f)
        assertEquals(1f, orangeSnapRatingProgress(0.2f, maxStars = 5, allowHalf = false), 1e-4f)
        assertEquals(2f, orangeSnapRatingProgress(1.1f, maxStars = 5, allowHalf = false), 1e-4f)
        assertEquals(2.5f, orangeSnapRatingProgress(2.4f, maxStars = 5, allowHalf = true), 1e-4f)
        assertEquals(0f, orangeSnapRatingProgress(Float.NaN, maxStars = 5, allowHalf = true), 1e-4f)
    }

    @Test
    fun unitStarVerticesArePrecomputedAndBounded() {
        assertEquals(20, ORANGE_UNIT_STAR_VERTICES.size)
        assertTrue(ORANGE_UNIT_STAR_VERTICES.all { it.isFinite() && it in -1.01f..1.01f })
        assertFalse(ORANGE_UNIT_STAR_VERTICES[0] == 0f && ORANGE_UNIT_STAR_VERTICES[1] == 0f)
        assertEquals(0f, ORANGE_UNIT_STAR_VERTICES[0], 1e-4f)
        assertEquals(-1f, ORANGE_UNIT_STAR_VERTICES[1], 1e-4f)
    }

    @Test
    fun sanitizeOtpInputClampsLengthRangeConsistently() {
        assertEquals("123", sanitizeOtpInput("12a345", length = 3))
        assertEquals("123456789012", sanitizeOtpInput("123456789012345", length = 12))
    }

    @Test
    fun topAppBarHorizontalPaddingAlignsWhenCompactWithoutNavIcon() {
        val margin = OrangeSpacing.CardHorizontalMargin
        assertEquals(10.dp to margin, resolveTopAppBarHorizontalPadding(effectiveCompact = true, hasNavigationIcon = true))
        assertEquals(margin to margin, resolveTopAppBarHorizontalPadding(effectiveCompact = true, hasNavigationIcon = false))
        assertEquals(margin to margin, resolveTopAppBarHorizontalPadding(effectiveCompact = false, hasNavigationIcon = true))
        assertEquals(margin to margin, resolveTopAppBarHorizontalPadding(effectiveCompact = false, hasNavigationIcon = false))
    }
}
