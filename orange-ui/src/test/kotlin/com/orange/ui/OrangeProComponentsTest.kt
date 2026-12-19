package com.orange.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class OrangeProComponentsTest {

    @Test
    fun normalizeBarRatiosScalesPositiveValuesAndHandlesEmpty() {
        assertEquals(emptyList<Float>(), normalizeBarRatios(emptyList()))
        assertEquals(listOf(0f, 0f), normalizeBarRatios(listOf(0f, -4f)))
        assertEquals(listOf(0.5f, 1f, 0.25f), normalizeBarRatios(listOf(50f, 100f, 25f)))
    }

    @Test
    fun buildDonutSweepAnglesRespectsGapsAndZeroTotal() {
        assertEquals(listOf(0f, 0f), buildDonutSweepAngles(listOf(0f, 0f)))
        val single = buildDonutSweepAngles(listOf(10f), totalSweep = 360f, gapDegrees = 6f)
        assertEquals(listOf(360f), single)
        val dual = buildDonutSweepAngles(listOf(30f, 70f), totalSweep = 360f, gapDegrees = 5f)
        assertEquals(2, dual.size)
        assertEquals(350f, dual.sum(), 0.01f)
    }

    @Test
    fun buildComparisonRatiosSumsToOne() {
        assertEquals(emptyList<Float>(), buildComparisonRatios(emptyList()))
        assertEquals(listOf(0.2f, 0.3f, 0.5f), buildComparisonRatios(listOf(2f, 3f, 5f)))
    }

    @Test
    fun flattenVisibleTreeRespectsExpandedIdsAndDepth() {
        val tree = listOf(
            OrangeTreeNode(
                id = "root",
                label = "orange-ui",
                children = listOf(
                    OrangeTreeNode(id = "charts", label = "OrangeCharts.kt"),
                    OrangeTreeNode(
                        id = "media",
                        label = "media",
                        children = listOf(OrangeTreeNode(id = "audio", label = "AudioBar")),
                    ),
                ),
            ),
        )
        val collapsed = flattenVisibleTree(tree, emptySet())
        assertEquals(listOf("root" to 0), collapsed.map { it.node.id to it.depth })

        val partial = flattenVisibleTree(tree, setOf("root"))
        assertEquals(
            listOf("root" to 0, "charts" to 1, "media" to 1),
            partial.map { it.node.id to it.depth },
        )

        val full = flattenVisibleTree(tree, setOf("root", "media"))
        assertEquals(
            listOf("root" to 0, "charts" to 1, "media" to 1, "audio" to 2),
            full.map { it.node.id to it.depth },
        )
    }

    @Test
    fun buildPaginationTokensCollapsesLongRangesCleanly() {
        assertEquals(
            listOf(
                OrangePaginationToken.Page(1),
                OrangePaginationToken.Page(2),
                OrangePaginationToken.Page(3),
            ),
            buildPaginationTokens(currentPage = 2, totalPages = 3),
        )
        assertEquals(
            listOf(
                OrangePaginationToken.Page(1),
                OrangePaginationToken.Ellipsis,
                OrangePaginationToken.Page(4),
                OrangePaginationToken.Page(5),
                OrangePaginationToken.Page(6),
                OrangePaginationToken.Ellipsis,
                OrangePaginationToken.Page(12),
            ),
            buildPaginationTokens(currentPage = 5, totalPages = 12),
        )
    }

    @Test
    fun chartsAndMathGuardNonFiniteOverflowAndSubUnitDonut() {
        assertEquals(0f, Float.NaN.coerceFiniteIn(0f, 1f), 1e-4f)
        assertEquals(0f, Float.POSITIVE_INFINITY.coerceFiniteIn(0f, 1f), 1e-4f)
        assertEquals(0f, Float.NEGATIVE_INFINITY.coerceFiniteIn(0f, 1f), 1e-4f)
        assertEquals(0.5f, Float.NaN.coerceFiniteIn(0f, 1f, fallback = 0.5f), 1e-4f)

        val barNonFinite = normalizeBarRatios(listOf(Float.NaN, Float.POSITIVE_INFINITY, -5f, 10f))
        assertEquals(listOf(0f, 0f, 0f, 1f), barNonFinite)
        val barHuge = normalizeBarRatios(listOf(Float.MAX_VALUE, Float.MAX_VALUE / 2f))
        assertEquals(1f, barHuge[0], 1e-4f)
        assertEquals(0.5f, barHuge[1], 1e-4f)

        val donutSubUnitPct = buildDonutPercentages(listOf(0.2f, 0.3f))
        assertEquals(listOf(40, 60), donutSubUnitPct)
        val donutBad = buildDonutSweepAngles(listOf(Float.NaN, Float.NEGATIVE_INFINITY, 1f, 1f), gapDegrees = 5f)
        assertEquals(0f, donutBad[0], 1e-4f)
        assertEquals(0f, donutBad[1], 1e-4f)
        assertEquals(350f, donutBad.sum(), 0.01f)

        val cmpBad = buildComparisonRatios(listOf(Float.NaN, Float.MAX_VALUE, Float.MAX_VALUE))
        assertEquals(0f, cmpBad[0], 1e-4f)
        assertEquals(0.5f, cmpBad[1], 1e-4f)
        assertEquals(0.5f, cmpBad[2], 1e-4f)

        val sparkBad = normalizeSparklinePoints(listOf(Float.NaN, 0f, 10f, Float.POSITIVE_INFINITY))
        assertEquals(listOf(0.5f, 0f, 1f, 0.5f), sparkBad)
        val sparkHuge = normalizeSparklinePoints(listOf(-Float.MAX_VALUE, 0f, Float.MAX_VALUE))
        assertEquals(0f, sparkHuge[0], 1e-4f)
        assertEquals(0.5f, sparkHuge[1], 1e-4f)
        assertEquals(1f, sparkHuge[2], 1e-4f)
    }
}
