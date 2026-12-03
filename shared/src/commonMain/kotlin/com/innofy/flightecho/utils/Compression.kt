package com.innofy.flightecho.utils

import com.ensody.kompressor.core.transform
import com.ensody.kompressor.zstd.ZstdCompressor
import com.ensody.kompressor.zstd.ZstdDecompressor

object Compression {
    fun compress(input: ByteArray): ByteArray {
        return ZstdCompressor(
            compressionLevel = 3
        ).transform(input)
    }

    fun decompress(input: ByteArray): ByteArray {
        return ZstdDecompressor().transform(input)
    }
}