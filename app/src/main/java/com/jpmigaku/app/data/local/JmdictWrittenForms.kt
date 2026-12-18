package com.jpmigaku.app.data.local

internal fun allWrittenForms(kanjiForms: List<String>, kanaForms: List<String>): List<String> =
    kanjiForms
        .filter(String::isNotBlank)
        .distinct()
        .ifEmpty { kanaForms.filter(String::isNotBlank).distinct() }
