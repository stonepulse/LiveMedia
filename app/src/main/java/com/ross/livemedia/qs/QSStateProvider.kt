package com.ross.livemedia.qs

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object QSStateProvider {
    private val _isQsOpen = MutableStateFlow(false)
    val isQsOpen = _isQsOpen.asStateFlow()

    private val _isMonitoringNeeded = MutableStateFlow(false)
    val isMonitoringNeeded = _isMonitoringNeeded.asStateFlow()

    fun updateQsState(isOpen: Boolean) {
        if (_isQsOpen.value != isOpen) {
            _isQsOpen.value = isOpen
        }
    }

    fun setMonitoringNeeded(needed: Boolean) {
        if (_isMonitoringNeeded.value != needed) {
            _isMonitoringNeeded.value = needed
            if (!needed) {
                _isQsOpen.value = false
            }
        }
    }
}
