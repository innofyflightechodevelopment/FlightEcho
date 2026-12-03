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

object VariableSerializer : KSerializer<VariableConfig> {
    override val descriptor = buildClassSerialDescriptor("VariableConfig")

    override fun serialize(
        encoder: Encoder,
        value: VariableConfig
    ) {
        TODO("Not yet implemented")
    }

    override fun deserialize(decoder: Decoder): VariableConfig {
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
    ): VariableConfig {
        return when (element) {
            is JsonPrimitive -> {
                if (!element.isString) {
                    throw SerializationException(
                        "Variable must be a string"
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
                    VariableConfig.Variable(
                        name = element.content
                    )
                }
            }

            is JsonArray -> {
                VariableConfig.VariableList(
                    "",
                    variables = element.map {
                        decodeElement(
                            it,
                            includeStack,
                            json
                        )
                    }
                )
            }

            is JsonObject -> {
                if (element.contains("variables")) {
                    json.decodeFromJsonElement<VariableConfig.VariableList>(element)
                } else {
                    json.decodeFromJsonElement<VariableConfig.Variable>(element)
                }
            }
        }
    }
}