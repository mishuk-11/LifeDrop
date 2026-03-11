package com.life.drop.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.life.drop.data.RequestRepository
import com.life.drop.model.BloodRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RequestViewModel @Inject constructor(
    private val requestRepository: RequestRepository
) : ViewModel() {

    // 1. SharedFlow for submission status feedback (Used by RequestsScreen)
    private val _submissionStatus = MutableSharedFlow<Boolean>()
    val submissionStatus: SharedFlow<Boolean> = _submissionStatus

    // NOTE: The data flows (_bloodRequests) and fetch functions (fetchFilteredRequests)
    // have been moved to HomeViewModel.kt to centralize data management.

    fun submitBloodRequest(request: BloodRequest) {
        viewModelScope.launch {
            requestRepository.submitRequest(request)
                .addOnSuccessListener {
                    // Signal success
                    viewModelScope.launch {
                        _submissionStatus.emit(true)
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("RequestViewModel", "Failed to submit blood request", e)
                    // Signal failure
                    viewModelScope.launch {
                        _submissionStatus.emit(false)
                    }
                }
        }
    }
}
