package com.example.habittracker.ui.quote

import android.content.Context
import android.content.Intent
import com.example.habittracker.R

/** Телефондағы «Бөлісу» терезесін ашады: WhatsApp, Telegram, Instagram және басқалары. */
fun shareQuote(context: Context, text: String, author: String) {
    val message = "«$text»\n— $author\n\nzenquotes.io"
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, message)
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share)))
}
