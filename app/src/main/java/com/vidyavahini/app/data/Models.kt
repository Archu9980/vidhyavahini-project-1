package com.vidyavahini.app.data

data class BusRoute(
    val id: String,
    val name: String,
    val stops: List<String>,
    val collegeDestination: String
)

data class BusPing(
    val routeId: String,
    val landmark: String,
    val timestamp: Long = System.currentTimeMillis(),
    val reportedBy: String = "Anonymous Student"
)

data class RouteStatus(
    val route: BusRoute,
    val lastPing: BusPing?,
    val estimatedMinutes: Int?,
    val isBreakdown: Boolean = false
)

// Simulated routes for Karnataka rural colleges
val SAMPLE_ROUTES = listOf(
    BusRoute(
        id = "route_1",
        name = "Mysuru - SJCE College",
        stops = listOf("Mysuru Bus Stand", "K.R. Circle", "Hebbal", "Vijayanagar", "SJCE"),
        collegeDestination = "SJCE College of Engineering"
    ),
    BusRoute(
        id = "route_2",
        name = "Mandya - NIE College",
        stops = listOf("Mandya Town", "K.M. Doddi", "Srirangapatna", "T. Narasipura", "NIE"),
        collegeDestination = "NIE Institute of Technology"
    ),
    BusRoute(
        id = "route_3",
        name = "Hassan - VVCE",
        stops = listOf("Hassan Bus Stand", "Shanthigrama", "Arakalagudu", "Belur", "VVCE"),
        collegeDestination = "Vidyavardhaka College of Engineering"
    ),
    BusRoute(
        id = "route_4",
        name = "Tumkur - SSIT",
        stops = listOf("Tumkur Bus Stand", "Sira Gate", "Pavagada", "Koratagere", "SSIT"),
        collegeDestination = "S.S.I.T Engineering College"
    )
)
