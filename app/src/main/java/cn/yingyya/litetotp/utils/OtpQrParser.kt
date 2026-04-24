package cn.yingyya.litetotp.utils

import androidx.core.net.toUri
import cn.yingyya.litetotp.room.entities.OtpAccount
import cn.yingyya.litetotp.utils.OtpQrParser.OtpType

class OtpQrParser {

    enum class OtpType {
        TOTP, HOTP
    }

    companion object
}

fun OtpQrParser.Companion.parse(content: String): OtpAccount {
    val uri = content.toUri()

    require(uri.scheme == "otpauth") {
        "Not an OTP QR code"
    }

    val type = when (uri.host) {
        "totp" -> OtpType.TOTP
        "hotp" -> OtpType.HOTP
        else -> error("Unsupported OTP type")
    }

    // 路径格式 /Issuer:Account
    val label = uri.path?.removePrefix("/") ?: ""
    val (issuerFromLabel, accountName) =
        label.split(":", limit = 2).let {
            when (it.size) {
                2 -> it[0] to it[1]
                else -> "" to it[0]
            }
        }

    val issuer = uri.getQueryParameter("issuer") ?: issuerFromLabel

    val secret = uri.getQueryParameter("secret")
        ?: error("Missing secret")

    val digits = uri.getQueryParameter("digits")?.toInt() ?: 6
    val period = uri.getQueryParameter("period")?.toInt() ?: 30
    val algorithm = uri.getQueryParameter("algorithm") ?: "SHA1"

    return OtpAccount(
        type = type,
        issuer = issuer,
        accountName = accountName,
        secret = secret,
        digits = digits,
        period = period,
        algorithm = algorithm
    )
}