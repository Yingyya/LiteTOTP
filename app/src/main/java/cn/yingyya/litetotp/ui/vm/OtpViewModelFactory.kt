package cn.yingyya.litetotp.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cn.yingyya.litetotp.room.dao.OtpAccountDao

class OtpViewModelFactory(private val otpAccountDao: OtpAccountDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OtpViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OtpViewModel(otpAccountDao) as T
        }
        throw IllegalStateException("Unknown ViewModel")
    }
}