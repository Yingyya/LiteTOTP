package cn.yingyya.litetotp.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cn.yingyya.litetotp.room.dao.OtpAccountDao
import cn.yingyya.litetotp.room.entities.OtpAccount

@Database(entities = [OtpAccount::class], version = 2, exportSchema = false)
abstract class LiteTOTPDatabase : RoomDatabase() {
    abstract fun otpAccount(): OtpAccountDao

    companion object {
        @Volatile
        private var instance: LiteTOTPDatabase? = null

        fun getDatabase(ctx: Context): LiteTOTPDatabase {
            return instance ?: synchronized(this) {
                val ins = Room.databaseBuilder(
                    ctx.applicationContext,
                    LiteTOTPDatabase::class.java,
                    "lite-totp-db"
                ).fallbackToDestructiveMigration(false).build()
                instance = ins
                ins
            }
        }
    }
}