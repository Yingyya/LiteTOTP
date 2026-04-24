package cn.yingyya.litetotp.utils

object Base32 {

    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

    fun decode(input: String): ByteArray {
        val cleaned = input.replace("=", "").uppercase()
        val buffer = ByteArray(cleaned.length * 5 / 8)

        var bitsLeft = 0
        var bufferPos = 0
        var currentByte = 0

        for (char in cleaned) {
            val value = ALPHABET.indexOf(char)
            if (value < 0) continue

            currentByte = (currentByte shl 5) or value
            bitsLeft += 5

            if (bitsLeft >= 8) {
                buffer[bufferPos++] =
                    (currentByte shr (bitsLeft - 8)).toByte()
                bitsLeft -= 8
            }
        }

        return buffer.copyOf(bufferPos)
    }
}