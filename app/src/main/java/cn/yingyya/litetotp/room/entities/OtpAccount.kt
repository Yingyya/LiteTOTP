package cn.yingyya.litetotp.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cn.yingyya.litetotp.utils.OtpQrParser

@Entity(tableName = "otp_accounts")
data class OtpAccount(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: OtpQrParser.OtpType,
    val issuer: String,
    val accountName: String,
    val secret: String,
    val digits: Int,
    val period: Int,
    val algorithm: String,
    val createdAt: Long = System.currentTimeMillis()
)
