package com.jeevabindu.app.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.jeevabindu.app.data.local.EmergencyRequestEntity
import com.jeevabindu.app.utils.Resource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmergencyRepository @Inject constructor(
    private val firestoreRepository: FirestoreRepository,
    private val offlineRepository: OfflineRepository,
    @ApplicationContext private val context: Context
) {
    private fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }

    fun getActiveRequests(): Flow<Resource<List<EmergencyRequestEntity>>> = flow {
        emit(Resource.Loading())
        if (isOnline()) {
            when (val response = firestoreRepository.getActiveRequests()) {
                is Resource.Success -> {
                    response.data?.let { offlineRepository.saveRequestsLocally(it) }
                    emit(Resource.Success(response.data ?: emptyList()))
                }
                is Resource.Error -> {
                    offlineRepository.getActiveRequestsLocally().collect { emit(Resource.Success(it)) }
                }
                else -> {}
            }
        } else {
            offlineRepository.getActiveRequestsLocally().collect { emit(Resource.Success(it)) }
        }
    }

    suspend fun respondToRequest(requestId: String, donorPhone: String): Resource<Boolean> {
        if (!isOnline()) return Resource.Error("Internet required to respond")
        val result = firestoreRepository.respondToRequest(requestId, donorPhone)
        if (result is Resource.Success) offlineRepository.incrementDonorCountLocally(requestId)
        return result
    }

    suspend fun createRequest(request: EmergencyRequestEntity): Resource<Boolean> {
        if (!isOnline()) return Resource.Error("Internet required to create request")
        val result = firestoreRepository.createEmergencyRequest(request)
        if (result is Resource.Success) offlineRepository.saveRequestsLocally(listOf(request))
        return result
    }
}
