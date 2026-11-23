package com.example.planmy.data.network

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive

/**
 * JSON configuration shared by every API call (Android and iOS).
 * - `ignoreUnknownKeys`: the backend may add fields without breaking older app versions.
 * - `explicitNulls = false`: null request fields are omitted, which the PUT /events/:id
 *   validator requires (it treats every field as optional, not nullable).
 */
val ApiJson: Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = false
}

/**
 * Postgres `bigint` columns (all ids and foreign keys) are returned by node-postgres as
 * JSON strings, e.g. `"id":"6"`. Accepts that, and a plain number in case the driver
 * configuration changes. Encodes as a number, which is what the backend's request
 * handlers accept (`Number(providerId)`).
 */
object BigIntIdSerializer : KSerializer<Long> {
    override val descriptor = PrimitiveSerialDescriptor("planmy.BigIntId", PrimitiveKind.LONG)

    override fun deserialize(decoder: Decoder): Long {
        val primitive = decoder.primitive("id")
        return primitive.content.toLongOrNull()
            ?: throw SerializationException("Expected a numeric id but got '${primitive.content}'")
    }

    override fun serialize(encoder: Encoder, value: Long) = encoder.encodeLong(value)
}

/**
 * Postgres `numeric` columns (`budget`, `price`, `paid_amount`, `rating`) are returned as
 * JSON strings such as `"1800.00"`. Freshly created rows can instead echo the value the
 * controller assigned (`String(payload.budget)` → `"6000"`), so both forms are accepted.
 */
object DecimalStringSerializer : KSerializer<Double> {
    override val descriptor = PrimitiveSerialDescriptor("planmy.DecimalString", PrimitiveKind.DOUBLE)

    override fun deserialize(decoder: Decoder): Double {
        val primitive = decoder.primitive("decimal")
        return primitive.content.toDoubleOrNull()
            ?: throw SerializationException("Expected a decimal value but got '${primitive.content}'")
    }

    override fun serialize(encoder: Encoder, value: Double) = encoder.encodeDouble(value)
}

private fun Decoder.primitive(what: String): JsonPrimitive {
    val element = (this as? JsonDecoder)?.decodeJsonElement()
        ?: throw SerializationException("The $what serializer only supports JSON")
    if (element !is JsonPrimitive || element is JsonNull) throw SerializationException("Expected a $what primitive but got $element")
    return element
}
