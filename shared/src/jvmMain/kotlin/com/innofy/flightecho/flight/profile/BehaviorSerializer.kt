package com.innofy.flightecho.flight.profile

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import java.io.File

object BehaviorSerializer : KSerializer<BehaviorConfig> {
    override val descriptor = buildClassSerialDescriptor("BehaviorConfig")

    override fun serialize(
        encoder: Encoder,
        value: BehaviorConfig
    ) {
        TODO("Not yet implemented")
    }

    override fun deserialize(decoder: Decoder): BehaviorConfig {
        val input = decoder as? JsonDecoder
            ?: throw SerializationException("JSON format required")

        return decodeElement(
            element = input.decodeJsonElement(),
            includeStack = emptySet(),
            json = input.json
        )
    }

    private fun decodeElement(
        element: JsonElement,
        includeStack: Set<File>,
        json: Json
    ): BehaviorConfig {
        return when (element) {
            is JsonPrimitive -> {
                if (!element.isString) {
                    throw SerializationException(
                        "Behavior must be a string"
                    )
                }

                if (element.content.startsWith("@include:")) {
                    val path = element.content.removePrefix("@include:").trim()
                    val file = File("profiles", path).canonicalFile

                    if (!file.exists()) {
                        throw SerializationException(
                            "Include file not found: $file"
                        )
                    }

                    if (file in includeStack) {
                        throw SerializationException(
                            "Circular include detected: $file"
                        )
                    }

                    val includedJson = json.parseToJsonElement(
                        file.readText()
                    )

                    decodeElement(
                        element = includedJson,
                        includeStack = includeStack + file,
                        json = json
                    )
                } else {
                    throw SerializationException(
                        "String behavior herhangi bir include içermiyor"
                    )
                }
            }

            is JsonArray -> {
                BehaviorConfig.BehaviorList(
                    "",
                    behaviors = element.map {
                        decodeElement(
                            it,
                            includeStack,
                            json
                        )
                    }
                )
            }

            is JsonObject -> {
                if (element.contains("behaviors")) {
                    json.decodeFromJsonElement<BehaviorConfig.BehaviorList>(element)
                } else {
                    json.decodeFromJsonElement<BehaviorConfig.Behavior>(element)
                }
            }
        }
    }
}