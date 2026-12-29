package com.socialx.ai.contacts

import java.text.Normalizer

fun normalizeName(name: String): String =
    Normalizer.normalize(name, Normalizer.Form.NFC).trim().replace(Regex("\\s+"), " ").lowercase()
