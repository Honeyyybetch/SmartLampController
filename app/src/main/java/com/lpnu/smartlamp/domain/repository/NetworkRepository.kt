package com.lpnu.smartlamp.domain.repository

import kotlinx.coroutines.flow.Flow

interface NetworkRepository {
    val isOnline: Flow<Boolean>
    fun isOnlineNow(): Boolean
}
