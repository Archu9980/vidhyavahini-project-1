package com.vidyavahini.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Simulated Firebase Repository.
 * In production, replace with actual Firebase Realtime Database calls:
 *   FirebaseDatabase.getInstance().getReference("pings").push().setValue(ping)
 */
object BusRepository {

    private val _pings = MutableStateFlow<List<BusPing>>(emptyList())
    val pings: StateFlow<List<BusPing>> = _pings.asStateFlow()

    private val _breakdowns = MutableStateFlow<Set<String>>(emptySet())
    val breakdowns: StateFlow<Set<String>> = _breakdowns.asStateFlow()

    fun submitPing(ping: BusPing) {
        val current = _pings.value.toMutableList()
        // Keep only latest ping per route
        current.removeAll { it.routeId == ping.routeId }
        current.add(ping)
        _pings.value = current
    }

    fun reportBreakdown(routeId: String) {
        _breakdowns.value = _breakdowns.value + routeId
        // Also clear any active ping for this route
        _pings.value = _pings.value.filter { it.routeId != routeId }
    }

    fun clearBreakdown(routeId: String) {
        _breakdowns.value = _breakdowns.value - routeId
    }

    fun getRouteStatus(route: BusRoute): RouteStatus {
        val ping = _pings.value.find { it.routeId == route.id }
        val isBreakdown = _breakdowns.value.contains(route.id)

        val etaMinutes: Int? = if (ping != null && !isBreakdown) {
            val stopIndex = route.stops.indexOfFirst { it == ping.landmark }
            val stopsRemaining = route.stops.size - 1 - stopIndex
            if (stopsRemaining > 0) stopsRemaining * 8 else 2 // 8 min avg per stop
        } else null

        return RouteStatus(
            route = route,
            lastPing = ping,
            estimatedMinutes = etaMinutes,
            isBreakdown = isBreakdown
        )
    }
}
