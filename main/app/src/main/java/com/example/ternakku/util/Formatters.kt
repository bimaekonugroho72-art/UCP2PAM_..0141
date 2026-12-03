package com.example.ternakku.util

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

fun formatRupiah(value: Int): String =
    "Rp " + NumberFormat.getInstance(Locale("in", "ID")).format(value)

/** Konversi milidetik UTC dari DatePicker menjadi "YYYY-MM-DD". */
fun millisToIsoDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
