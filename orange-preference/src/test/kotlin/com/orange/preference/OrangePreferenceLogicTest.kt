package com.orange.preference

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.classifyOrangeWindow
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.shape.G2TopRoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangePreferenceLogicTest {

    @Test
    fun resolvePreferenceOptionLabelHandlesBoundsAndEmptyList() {
        val options = listOf("真实", "自然", "柔和")
        assertEquals("", resolvePreferenceOptionLabel(emptyList(), 0))
        assertEquals("真实", resolvePreferenceOptionLabel(options, -1))
        assertEquals("柔和", resolvePreferenceOptionLabel(options, 3))
        assertEquals("真实", resolvePreferenceOptionLabel(options, 0))
        assertEquals("柔和", resolvePreferenceOptionLabel(options, 2))
        assertEquals("唯一", resolvePreferenceOptionLabel(listOf("唯一"), 5))
    }

    @Test
    fun clampPreferenceOptionIndexHandlesEmptyAndOutOfBounds() {
        assertEquals(-1, clampPreferenceOptionIndex(optionCount = 0, selectedIndex = 0))
        assertEquals(-1, clampPreferenceOptionIndex(optionCount = -3, selectedIndex = 2))
        assertEquals(0, clampPreferenceOptionIndex(optionCount = 3, selectedIndex = -2))
        assertEquals(1, clampPreferenceOptionIndex(optionCount = 3, selectedIndex = 1))
        assertEquals(2, clampPreferenceOptionIndex(optionCount = 3, selectedIndex = 99))
    }

    @Test
    fun resolvePreferenceCardPositionHandlesSingleZeroAndNegativeCounts() {
        assertEquals(OrangePreferenceCardPosition.Single, resolvePreferenceCardPosition(index = 0, count = 1))
        assertEquals(OrangePreferenceCardPosition.Single, resolvePreferenceCardPosition(index = 0, count = 0))
        assertEquals(OrangePreferenceCardPosition.Single, resolvePreferenceCardPosition(index = 2, count = -5))
    }

    @Test
    fun resolvePreferenceCardPositionHandlesTwoItemGroup() {
        assertEquals(OrangePreferenceCardPosition.First, resolvePreferenceCardPosition(index = 0, count = 2))
        assertEquals(OrangePreferenceCardPosition.Last, resolvePreferenceCardPosition(index = 1, count = 2))
    }

    @Test
    fun resolvePreferenceCardPositionHandlesMultiItemAndOutOfBoundsIndices() {
        assertEquals(OrangePreferenceCardPosition.First, resolvePreferenceCardPosition(index = -1, count = 4))
        assertEquals(OrangePreferenceCardPosition.First, resolvePreferenceCardPosition(index = 0, count = 4))
        assertEquals(OrangePreferenceCardPosition.Middle, resolvePreferenceCardPosition(index = 1, count = 4))
        assertEquals(OrangePreferenceCardPosition.Middle, resolvePreferenceCardPosition(index = 2, count = 4))
        assertEquals(OrangePreferenceCardPosition.Last, resolvePreferenceCardPosition(index = 3, count = 4))
        assertEquals(OrangePreferenceCardPosition.Last, resolvePreferenceCardPosition(index = 10, count = 4))
    }

    @Test
    fun shouldShowPreferenceCardBottomDividerOnlyForFirstAndMiddle() {
        assertFalse(shouldShowPreferenceCardBottomDivider(OrangePreferenceCardPosition.Single))
        assertTrue(shouldShowPreferenceCardBottomDivider(OrangePreferenceCardPosition.First))
        assertTrue(shouldShowPreferenceCardBottomDivider(OrangePreferenceCardPosition.Middle))
        assertFalse(shouldShowPreferenceCardBottomDivider(OrangePreferenceCardPosition.Last))
    }

    @Test
    fun resolvePreferenceCardShapeMatchesOriginOsG2Corners() {
        val radius = OrangeSpacing.CardCornerRadius
        assertEquals(G2RoundedCornerShape(radius), resolvePreferenceCardShape(OrangePreferenceCardPosition.Single))
        assertEquals(G2TopRoundedCornerShape(radius), resolvePreferenceCardShape(OrangePreferenceCardPosition.First))
        assertEquals(RectangleShape, resolvePreferenceCardShape(OrangePreferenceCardPosition.Middle))
        assertEquals(
            G2RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomEnd = radius, bottomStart = radius),
            resolvePreferenceCardShape(OrangePreferenceCardPosition.Last),
        )
    }

    @Test
    fun resolvePreferenceFormMaxWidthRespectsFlagAndWindowFormFactor() {
        val phonePortrait = classifyOrangeWindow(widthDp = 392.dp, heightDp = 844.dp)
        val phoneLandscape = classifyOrangeWindow(widthDp = 844.dp, heightDp = 392.dp)
        val foldable = classifyOrangeWindow(widthDp = 841.dp, heightDp = 701.dp)
        val tablet = classifyOrangeWindow(widthDp = 1280.dp, heightDp = 800.dp)

        assertEquals(Dp.Unspecified, resolvePreferenceFormMaxWidth(false, foldable))
        assertEquals(Dp.Unspecified, resolvePreferenceFormMaxWidth(false, tablet))
        assertEquals(Dp.Unspecified, resolvePreferenceFormMaxWidth(true, phonePortrait))
        assertEquals(560.dp, resolvePreferenceFormMaxWidth(true, phoneLandscape))
        assertEquals(560.dp, resolvePreferenceFormMaxWidth(true, foldable))
        assertEquals(560.dp, resolvePreferenceFormMaxWidth(true, tablet))
    }

    @Test
    fun canSubmitPreferenceTextInputEvaluatesPredicate() {
        val nonBlank: (String) -> Boolean = { it.isNotBlank() }
        assertFalse(canSubmitPreferenceTextInput("", nonBlank))
        assertFalse(canSubmitPreferenceTextInput("   ", nonBlank))
        assertTrue(canSubmitPreferenceTextInput("Alice", nonBlank))
        assertTrue(canSubmitPreferenceTextInput("", { true }))
    }

    @Test
    fun resolvePreferenceTextInputKeyboardOptionsRespectsExplicitAndMultiline() {
        assertEquals(
            ImeAction.Done,
            resolvePreferenceTextInputKeyboardOptions(KeyboardOptions.Default, ImeAction.Done, singleLine = true).imeAction,
        )
        assertEquals(
            ImeAction.Send,
            resolvePreferenceTextInputKeyboardOptions(KeyboardOptions.Default, ImeAction.Send, singleLine = true).imeAction,
        )
        assertEquals(
            ImeAction.Default,
            resolvePreferenceTextInputKeyboardOptions(KeyboardOptions.Default, ImeAction.Done, singleLine = false).imeAction,
        )
        assertEquals(
            ImeAction.Send,
            resolvePreferenceTextInputKeyboardOptions(KeyboardOptions.Default, ImeAction.Send, singleLine = false).imeAction,
        )
        assertEquals(
            ImeAction.Search,
            resolvePreferenceTextInputKeyboardOptions(KeyboardOptions(imeAction = ImeAction.Search), ImeAction.Done, singleLine = true).imeAction,
        )
    }

    @Test
    fun formatPreferenceTextInputDisplayValueMasksDefaultPasswordsOnly() {
        assertEquals("", formatPreferenceTextInputDisplayValue("", isPassword = true, useDefaultMask = true))
        assertEquals("••••••", formatPreferenceTextInputDisplayValue("secret", isPassword = true, useDefaultMask = true))
        assertEquals(
            "••••••••••••",
            formatPreferenceTextInputDisplayValue("1234567890123456", isPassword = true, useDefaultMask = true),
        )
        assertEquals("••", formatPreferenceTextInputDisplayValue("🔑🔒", isPassword = true, useDefaultMask = true))
        assertEquals("secret", formatPreferenceTextInputDisplayValue("secret", isPassword = true, useDefaultMask = false))
        assertEquals("secret", formatPreferenceTextInputDisplayValue("secret", isPassword = false, useDefaultMask = true))
    }

    @Test
    fun shouldScrollPreferenceTextInputDialogOnlyWhenMultiline() {
        assertFalse(shouldScrollPreferenceTextInputDialog(singleLine = true))
        assertTrue(shouldScrollPreferenceTextInputDialog(singleLine = false))
    }

    @Test
    fun shouldEmitPreferenceFooterAndCardSectionGapCoordinateCleanly() {
        assertFalse(shouldEmitPreferenceFooter(null))
        assertFalse(shouldEmitPreferenceFooter(""))
        assertTrue(shouldEmitPreferenceFooter("说明文字"))

        assertTrue(shouldApplyPreferenceCardSectionGap(OrangePreferenceCardPosition.Single, null))
        assertTrue(shouldApplyPreferenceCardSectionGap(OrangePreferenceCardPosition.Last, ""))
        assertFalse(shouldApplyPreferenceCardSectionGap(OrangePreferenceCardPosition.First, null))
        assertFalse(shouldApplyPreferenceCardSectionGap(OrangePreferenceCardPosition.Middle, ""))
        assertFalse(shouldApplyPreferenceCardSectionGap(OrangePreferenceCardPosition.Single, "说明文字"))
        assertFalse(shouldApplyPreferenceCardSectionGap(OrangePreferenceCardPosition.Last, "说明文字"))
    }

    @Test
    fun resolvePreferenceChoiceListMaxHeightCapsAt360AndAdaptsToCompactHeight() {
        assertEquals(360.dp, resolvePreferenceChoiceListMaxHeight(844.dp))
        assertEquals(360.dp, resolvePreferenceChoiceListMaxHeight(540.dp))
        assertEquals(212.dp, resolvePreferenceChoiceListMaxHeight(392.dp))
        assertEquals(120.dp, resolvePreferenceChoiceListMaxHeight(240.dp))
    }
}
