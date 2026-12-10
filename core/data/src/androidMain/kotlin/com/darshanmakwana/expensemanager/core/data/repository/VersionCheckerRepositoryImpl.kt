package com.darshanmakwana.expensemanager.core.data.repository

import android.os.Build
import com.darshanmakwana.expensemanager.core.repository.VersionCheckerRepository

class VersionCheckerRepositoryImpl : VersionCheckerRepository {

    override fun isAndroidQAndAbove(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    override fun isAndroidTiramisuAndAbove(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
}
