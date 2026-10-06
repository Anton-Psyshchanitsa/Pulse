package com.pulse.mobile.data.remote

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import java.time.Instant

class InstantTypeAdapter : TypeAdapter<Instant>() {
    override fun write(out: JsonWriter, value: Instant?) {
        if (value == null) {
            out.nullValue()
        } else {
            out.value(value.toString())
        }
    }

    override fun read(input: JsonReader): Instant? =
        when (input.peek()) {
            JsonToken.NULL -> {
                input.nextNull()
                null
            }
            JsonToken.STRING -> Instant.parse(input.nextString())
            else -> throw IllegalStateException("Expected an ISO-8601 instant")
        }
}
