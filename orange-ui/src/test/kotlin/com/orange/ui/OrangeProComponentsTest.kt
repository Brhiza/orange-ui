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
}
