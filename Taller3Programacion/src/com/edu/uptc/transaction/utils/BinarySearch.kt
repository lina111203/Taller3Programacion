package com.edu.uptc.transaction.utils

fun <T, K: Comparable<K>> binarySearch(list: List<T>, key: K, selector: (T) -> K): T? {
    var low = 0
    var high = list.size - 1

    while (low <= high) {
        val mid = (low + high) / 2
        val value = selector(list[mid])

        when {
            value == key -> return list[mid]
            value < key -> low = mid + 1
            else -> high = mid - 1
        }
    }
    return null
}
