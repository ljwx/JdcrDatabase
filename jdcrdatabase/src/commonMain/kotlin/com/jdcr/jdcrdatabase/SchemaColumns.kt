package com.jdcr.jdcrdatabase

internal fun missingRequiredColumns(actual: List<String>, expected: List<String>): List<String> {
    val actualNames = actual.toSet()
    return expected.filterNot(actualNames::contains)
}
