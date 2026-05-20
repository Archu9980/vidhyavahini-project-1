package com.vidyavahini.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vidyavahini.app.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UiState(
    val routes: List<BusRoute> = SAMPLE_ROUTES,
    val selectedRoute: BusRoute? = null,
    val routeStatuses: Map<String, RouteStatus> = emptyMap(),
    val showPingDialog: Boolean = false,
    val showSafeReachDialog: Boolean = false,
    val pingSuccess: Boolean = false
)

class VidyaVahiniViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(BusRepository.pings, BusRepository.breakdowns) { _, _ ->
                refreshStatuses()
            }.collect()
        }
    }

    private fun refreshStatuses() {
        val statuses = SAMPLE_ROUTES.associate { route ->
            route.id to BusRepository.getRouteStatus(route)
        }
        _uiState.update { it.copy(routeStatuses = statuses) }
    }

    fun selectRoute(route: BusRoute) {
        _uiState.update { it.copy(selectedRoute = route) }
    }

    fun clearSelectedRoute() {
        _uiState.update { it.copy(selectedRoute = null, pingSuccess = false) }
    }

    fun showPingDialog() {
        _uiState.update { it.copy(showPingDialog = true) }
    }

    fun dismissPingDialog() {
        _uiState.update { it.copy(showPingDialog = false) }
    }

    fun submitPing(landmark: String) {
        val route = _uiState.value.selectedRoute ?: return
        val ping = BusPing(
            routeId = route.id,
            landmark = landmark
        )
        BusRepository.submitPing(ping)
        refreshStatuses()
        _uiState.update { it.copy(showPingDialog = false, pingSuccess = true) }
    }

    fun reportBreakdown() {
        val route = _uiState.value.selectedRoute ?: return
        BusRepository.reportBreakdown(route.id)
        refreshStatuses()
    }

    fun clearBreakdown() {
        val route = _uiState.value.selectedRoute ?: return
        BusRepository.clearBreakdown(route.id)
        refreshStatuses()
    }

    fun showSafeReach() {
        _uiState.update { it.copy(showSafeReachDialog = true) }
    }

    fun dismissSafeReach() {
        _uiState.update { it.copy(showSafeReachDialog = false) }
    }
}
