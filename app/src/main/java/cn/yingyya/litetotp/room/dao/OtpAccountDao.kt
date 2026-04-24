package cn.yingyya.litetotp.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cn.yingyya.litetotp.room.entities.OtpAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface OtpAccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: OtpAccount)

    @Update
    suspend fun update(account: OtpAccount)

    @Delete
    suspend fun delete(account: OtpAccount)

    @Query("select * from otp_accounts")
    suspend fun list(): List<OtpAccount>

    @Query("select * from otp_accounts")
    fun listFlow(): Flow<List<OtpAccount>>

    @Query("select secret from otp_accounts")
    suspend fun getAllSecrets(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accounts: List<OtpAccount>)
}