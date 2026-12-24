package com.orange.core.theme

import androidx.compose.runtime.Immutable
import java.util.Collections

/**
 * 面向 Compose 稳定性的不可变列表包装器，避免标准 [List] 接口在跨模块参数中触发不稳定判定。
 *
 * 通过防御性复制与只读视图确保外部修改源集合不会影响已包装实例，并保持标准 [List] 的结构化相等语义。
 */
@Immutable
class OrangeImmutableList<out T> private constructor(
    private val backing: List<T>,
) : List<T> by backing {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return backing == other
    }

    override fun hashCode(): Int = backing.hashCode()

    override fun toString(): String = backing.toString()

    companion object {
        private val Empty: OrangeImmutableList<Nothing> = OrangeImmutableList(emptyList())

        @Suppress("UNCHECKED_CAST")
        internal fun <T> empty(): OrangeImmutableList<T> = Empty as OrangeImmutableList<T>

        internal fun <T> fromOwnedCopy(copy: List<T>): OrangeImmutableList<T> = when (copy.size) {
            0 -> empty()
            1 -> OrangeImmutableList(copy)
            else -> OrangeImmutableList(Collections.unmodifiableList(copy))
        }
    }
}

/**
 * 创建包含给定元素的 [OrangeImmutableList]，空参数复用统一空实例。
 */
fun <T> orangeImmutableListOf(vararg elements: T): OrangeImmutableList<T> =
    if (elements.isEmpty()) {
        OrangeImmutableList.empty()
    } else {
        OrangeImmutableList.fromOwnedCopy(elements.toList())
    }

/**
 * 将任意 [List] 转为 [OrangeImmutableList]；若本身已是 [OrangeImmutableList] 则直接复用。
 */
fun <T> List<T>.toOrangeImmutableList(): OrangeImmutableList<T> = when {
    this is OrangeImmutableList<T> -> this
    isEmpty() -> OrangeImmutableList.empty()
    else -> OrangeImmutableList.fromOwnedCopy(toList())
}
