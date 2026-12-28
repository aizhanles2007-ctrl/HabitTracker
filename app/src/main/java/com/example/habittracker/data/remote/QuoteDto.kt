package com.example.habittracker.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** ZenQuotes жауабындағы бір цитата: q = мәтіні, a = авторы. */
@Serializable
data class QuoteDto(
    @SerialName("q") val text: String = "",
    @SerialName("a") val author: String = ""
)
