package cn.yingyya.litetotp.utils

import cn.yingyya.litetotp.room.entities.OtpAccount
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.experimental.and
import kotlin.math.pow

object OtpGenerator {
    fun generate(account: OtpAccount, counter: Long = 0L): String {
        return when (account.type) {
            OtpQrParser.OtpType.TOTP ->
                generateTotp(
                    secret = account.secret,
                    digits = account.digits,
                    period = account.period,
                    algorithm = account.algorithm
                )

            OtpQrParser.OtpType.HOTP ->
                generateHotp(
                    secret = account.secret,
                    counter = counter,
                    digits = account.digits,
                    algorithm = account.algorithm
                )
        }
    }

    /**
     * TOTP（基于时间）
     */
    fun generateTotp(
        secret: String,
        digits: Int,
        period: Int,
        algorithm: String,
        timeMillis: Long = System.currentTimeMillis()
    ): String {
        val timeStep = timeMillis / 1000 / period
        return generateHotp(secret, timeStep, digits, algorithm)
    }

    /**
     * HOTP（RFC 4226）
     */
    fun generateHotp(
        secret: String,
        counter: Long,
        digits: Int,
        algorithm: String
    ): String {
        val key = Base32.decode(secret)
        val data = ByteBuffer.allocate(8)
            .order(ByteOrder.BIG_ENDIAN)
            .putLong(counter)
            .array()

        val mac = Mac.getInstance("Hmac$algorithm")
        mac.init(SecretKeySpec(key, "Hmac$algorithm"))

        val hash = mac.doFinal(data)

        val offset = hash.last() and 0x0F
        val binary =
            ((hash[offset.toInt()].toInt() and 0x7F) shl 24) or
                    ((hash[offset + 1].toInt() and 0xFF) shl 16) or
                    ((hash[offset + 2].toInt() and 0xFF) shl 8) or
                    (hash[offset + 3].toInt() and 0xFF)

        val otp = binary % 10.0.pow(digits).toInt()

        return otp.toString().padStart(digits, '0')
    }
}