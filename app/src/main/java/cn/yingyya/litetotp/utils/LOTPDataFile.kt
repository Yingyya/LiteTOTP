package cn.yingyya.litetotp.utils

import android.content.Context
import android.net.Uri
import cn.yingyya.litetotp.room.entities.OtpAccount
import java.io.*
import java.security.KeyStore
import javax.crypto.*
import javax.crypto.spec.GCMParameterSpec

data object LOTPDataFile {

    private const val MAGIC_NUMBER = 0x4C6974654F545020L
    private const val VERSION = 2

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "LOTP_AES_KEY"

    fun exportTo(
        context: Context,
        uri: Uri,
        dataList: List<OtpAccount>
    ): Result<Unit> = runCatching {

        val key = getOrCreateKey()

        val raw = buildRawData(dataList)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)

        val iv = cipher.iv
        val encrypted = cipher.doFinal(raw)

        val os = context.contentResolver.openOutputStream(uri)
            ?: throw IOException("Cannot open output stream")

        DataOutputStream(BufferedOutputStream(os)).use { dos ->
            dos.writeLong(MAGIC_NUMBER)
            dos.writeInt(VERSION)

            dos.writeInt(iv.size)
            dos.write(iv)

            dos.writeInt(encrypted.size)
            dos.write(encrypted)
        }
    }

    fun importFrom(
        context: Context,
        uri: Uri
    ): Result<List<OtpAccount>> = runCatching {

        val key = getOrCreateKey()

        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Cannot open input stream")

        DataInputStream(BufferedInputStream(input)).use { dis ->

            val magic = dis.readLong()
            require(magic == MAGIC_NUMBER) { "Invalid file" }

            val version = dis.readInt()
            require(version == VERSION) { "Unsupported version" }

            val ivSize = dis.readInt()
            val iv = ByteArray(ivSize).also { dis.readFully(it) }

            val dataSize = dis.readInt()
            val encrypted = ByteArray(dataSize).also { dis.readFully(it) }

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                key,
                GCMParameterSpec(128, iv)
            )

            val raw = cipher.doFinal(encrypted)

            return@runCatching parseRawData(raw)
        }
    }

    // =============================
    // 🔐 Keystore Key
    // =============================

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply {
            load(null)
        }

        val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(
            "AES",
            ANDROID_KEYSTORE
        )

        val spec = android.security.keystore.KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or
                    android.security.keystore.KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(false)
            .build()

        generator.init(spec)
        return generator.generateKey()
    }

    private fun buildRawData(list: List<OtpAccount>): ByteArray {
        val baos = ByteArrayOutputStream()
        DataOutputStream(BufferedOutputStream(baos)).use { dos ->

            dos.writeInt(list.size)

            for (item in list) {
                dos.writeLong(item.id)
                dos.writeUTF(item.type.name)
                dos.writeUTF(item.issuer)
                dos.writeUTF(item.accountName)

                val secretBytes = item.secret.toByteArray()
                dos.writeInt(secretBytes.size)
                dos.write(secretBytes)

                dos.writeInt(item.digits)
                dos.writeInt(item.period)
                dos.writeUTF(item.algorithm)
                dos.writeLong(item.createdAt)
            }
        }
        return baos.toByteArray()
    }

    private fun parseRawData(bytes: ByteArray): List<OtpAccount> {
        val result = mutableListOf<OtpAccount>()

        DataInputStream(
            BufferedInputStream(ByteArrayInputStream(bytes))
        ).use { dis ->

            val size = dis.readInt()

            repeat(size) {
                val id = dis.readLong()
                val type = OtpQrParser.OtpType.valueOf(dis.readUTF())
                val issuer = dis.readUTF()
                val accountName = dis.readUTF()

                val secretSize = dis.readInt()
                val secretBytes = ByteArray(secretSize)
                dis.readFully(secretBytes)

                val digits = dis.readInt()
                val period = dis.readInt()
                val algorithm = dis.readUTF()
                val createdAt = dis.readLong()

                result += OtpAccount(
                    id,
                    type,
                    issuer,
                    accountName,
                    String(secretBytes),
                    digits,
                    period,
                    algorithm,
                    createdAt
                )
            }
        }

        return result
    }
}