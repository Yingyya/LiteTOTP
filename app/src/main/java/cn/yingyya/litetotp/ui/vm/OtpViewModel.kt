package cn.yingyya.litetotp.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.yingyya.litetotp.room.dao.OtpAccountDao
import cn.yingyya.litetotp.room.entities.OtpAccount
import cn.yingyya.litetotp.utils.OtpQrParser
import cn.yingyya.litetotp.utils.parse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OtpViewModel(private val otpAccountDao: OtpAccountDao) : ViewModel() {
    val otpAccounts: Flow<List<OtpAccount>> = otpAccountDao.listFlow()

    suspend fun addOtpAccount(otpAccount: OtpAccount) {
        otpAccountDao.insert(otpAccount)
    }

    suspend fun deleteOtpAccount(otpAccount: OtpAccount) {
        otpAccountDao.delete(otpAccount)
    }

    fun handleQrResult(content: String, onSuccess: () -> Unit, onFailure: (Throwable) -> Unit) {
        runCatching {
            OtpQrParser.parse(content)
        }.onSuccess { account ->
            viewModelScope.launch {
                addOtpAccount(account)
            }
            onSuccess()
        }.onFailure(onFailure)
    }

    fun importAccounts(
        accounts: List<OtpAccount>,
        onResult: (imported: Int, skipped: Int) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val existingSecrets = otpAccountDao.getAllSecrets()

            val newAccounts = accounts.filter { it.secret !in existingSecrets }

            val importedCount = newAccounts.size
            val skippedCount = accounts.size - importedCount

            if (newAccounts.isNotEmpty()) {
                val accountsToInsert = newAccounts.map { it.copy(id = 0) }
                otpAccountDao.insertAll(accountsToInsert)
            }

            withContext(Dispatchers.Main) {
                onResult(importedCount, skippedCount)
            }
        }
    }
}