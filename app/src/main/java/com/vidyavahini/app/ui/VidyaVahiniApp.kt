package com.vidyavahini.app.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vidyavahini.app.data.BusRoute
import com.vidyavahini.app.data.RouteStatus
import com.vidyavahini.app.viewmodel.VidyaVahiniViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VidyaVahiniApp(viewModel: VidyaVahiniViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.selectedRoute == null) {
        RouteListScreen(
            routes = uiState.routes,
            statuses = uiState.routeStatuses,
            onRouteClick = viewModel::selectRoute
        )
    } else {
        RouteDetailScreen(
            route = uiState.selectedRoute!!,
            status = uiState.routeStatuses[uiState.selectedRoute!!.id],
            showPingDialog = uiState.showPingDialog,
            showSafeReachDialog = uiState.showSafeReachDialog,
            pingSuccess = uiState.pingSuccess,
            onBack = viewModel::clearSelectedRoute,
            onPingClick = viewModel::showPingDialog,
            onPingSubmit = viewModel::submitPing,
            onPingDismiss = viewModel::dismissPingDialog,
            onBreakdownReport = viewModel::reportBreakdown,
            onClearBreakdown = viewModel::clearBreakdown,
            onSafeReach = viewModel::showSafeReach,
            onSafeReachDismiss = viewModel::dismissSafeReach
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteListScreen(
    routes: List<BusRoute>,
    statuses: Map<String, RouteStatus>,
    onRouteClick: (BusRoute) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Vidya-Vahini 🚌", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Rural Student Commute Buddy", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                InfoBanner()
                Spacer(modifier = Modifier.height(8.dp))
                Text("Select Your Route", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
            }
            items(routes) { route ->
                RouteCard(
                    route = route,
                    status = statuses[route.id],
                    onClick = { onRouteClick(route) }
                )
            }
        }
    }
}

@Composable
fun InfoBanner() {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("ℹ️", fontSize = 24.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Students: Tap your route, then \"Bus Ping\" when you see the bus at a landmark. All students on this route will get an update!",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteCard(route: BusRoute, status: RouteStatus?, onClick: () -> Unit) {
    val hasBreakdown = status?.isBreakdown == true
    val hasPing = status?.lastPing != null && !hasBreakdown
    val eta = status?.estimatedMinutes

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when {
                hasBreakdown -> MaterialTheme.colorScheme.errorContainer
                hasPing -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DirectionsBus, contentDescription = null,
                    tint = if (hasBreakdown) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(route.name, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                    modifier = Modifier.weight(1f))
                StatusChip(hasBreakdown, hasPing, eta)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("→ ${route.collegeDestination}", fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (hasPing && status?.lastPing != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "📍 Bus last seen at: ${status.lastPing.landmark}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
            if (hasBreakdown) {
                Spacer(modifier = Modifier.height(6.dp))
                Text("⚠️ Breakdown reported! Seek alternatives.", fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun StatusChip(isBreakdown: Boolean, hasPing: Boolean, eta: Int?) {
    val (label, color) = when {
        isBreakdown -> "Breakdown" to MaterialTheme.colorScheme.error
        hasPing && eta != null -> "~$eta min" to MaterialTheme.colorScheme.primary
        hasPing -> "Active" to MaterialTheme.colorScheme.primary
        else -> "No update" to MaterialTheme.colorScheme.outline
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 12.sp, color = color, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailScreen(
    route: BusRoute,
    status: RouteStatus?,
    showPingDialog: Boolean,
    showSafeReachDialog: Boolean,
    pingSuccess: Boolean,
    onBack: () -> Unit,
    onPingClick: () -> Unit,
    onPingSubmit: (String) -> Unit,
    onPingDismiss: () -> Unit,
    onBreakdownReport: () -> Unit,
    onClearBreakdown: () -> Unit,
    onSafeReach: () -> Unit,
    onSafeReachDismiss: () -> Unit
) {
    val hasBreakdown = status?.isBreakdown == true
    val eta = status?.estimatedMinutes

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(route.name, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ETA Card
            ETACard(status, eta, hasBreakdown)

            // Route Line Map
            RouteLineDisplay(route, status)

            // Action Buttons
            if (pingSuccess) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Ping sent! All students on this route are updated.", fontSize = 14.sp)
                    }
                }
            }

            Text("Actions", fontWeight = FontWeight.Bold, fontSize = 16.sp)

            // Bus Ping Button
            Button(
                onClick = onPingClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !hasBreakdown
            ) {
                Icon(Icons.Default.TouchApp, null)
                Spacer(Modifier.width(8.dp))
                Text("🚌 Bus Ping — I just saw the bus!")
            }

            // Breakdown Button
            if (!hasBreakdown) {
                OutlinedButton(
                    onClick = onBreakdownReport,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Warning, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Report Breakdown / Cancellation")
                }
            } else {
                OutlinedButton(
                    onClick = onClearBreakdown,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Clear Breakdown — Bus is running again")
                }
            }

            // Safe Reach Button
            FilledTonalButton(
                onClick = onSafeReach,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CheckCircle, null)
                Spacer(Modifier.width(8.dp))
                Text("✅ Safe-Reach — Notify Parents/Friends")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Ping Dialog
        if (showPingDialog) {
            PingDialog(
                stops = route.stops,
                onSubmit = onPingSubmit,
                onDismiss = onPingDismiss
            )
        }

        // Safe Reach Dialog
        if (showSafeReachDialog) {
            AlertDialog(
                onDismissRequest = onSafeReachDismiss,
                icon = { Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Safe Reach Notification") },
                text = { Text("📩 Notification sent!\n\n\"I have safely reached ${route.collegeDestination}. No need to worry. — Vidya-Vahini App\"") },
                confirmButton = {
                    TextButton(onClick = onSafeReachDismiss) { Text("OK") }
                }
            )
        }
    }
}

@Composable
fun ETACard(status: RouteStatus?, eta: Int?, hasBreakdown: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when {
                hasBreakdown -> MaterialTheme.colorScheme.errorContainer
                eta != null -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                hasBreakdown -> {
                    Text("⚠️", fontSize = 48.sp)
                    Text("Breakdown Reported", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error)
                    Text("Seek alternative transport", fontSize = 14.sp)
                }
                eta != null -> {
                    Text("🚌", fontSize = 48.sp)
                    Text("Bus Expected In", fontSize = 14.sp)
                    Text("~$eta minutes", fontSize = 36.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary)
                    status?.lastPing?.let {
                        Text("Last seen at: ${it.landmark}", fontSize = 13.sp)
                    }
                }
                else -> {
                    Text("📍", fontSize = 48.sp)
                    Text("No update yet", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Be the first to ping when you see the bus!", fontSize = 13.sp,
                        textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun RouteLineDisplay(route: BusRoute, status: RouteStatus?) {
    val lastPingStop = status?.lastPing?.landmark

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Route Line", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(12.dp))
            route.stops.forEachIndexed { index, stop ->
                val isActive = stop == lastPingStop
                val isPassed = lastPingStop != null &&
                        route.stops.indexOf(lastPingStop) > index

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Circle indicator
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isActive -> MaterialTheme.colorScheme.primary
                                    isPassed -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isActive) {
                            Icon(Icons.Default.DirectionsBus, null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp))
                        } else {
                            Text("${index + 1}", fontSize = 10.sp,
                                color = if (isPassed) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        stop,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        color = if (isActive) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp
                    )
                    if (isActive) {
                        Spacer(Modifier.width(8.dp))
                        Text("← bus here", fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
                if (index < route.stops.size - 1) {
                    Box(
                        modifier = Modifier
                            .padding(start = 11.dp)
                            .width(2.dp)
                            .height(20.dp)
                            .background(
                                if (isPassed) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun PingDialog(stops: List<String>, onSubmit: (String) -> Unit, onDismiss: () -> Unit) {
    var selected by remember { mutableStateOf(stops.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.TouchApp, null) },
        title = { Text("Bus Ping") },
        text = {
            Column {
                Text("Where did you see the bus?", fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                stops.forEach { stop ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = stop }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected == stop, onClick = { selected = stop })
                        Spacer(Modifier.width(8.dp))
                        Text(stop, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(selected) }) { Text("Send Ping 🚌") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
