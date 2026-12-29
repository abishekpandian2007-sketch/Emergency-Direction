package com.team.emergencydirection.model

data class ActiveEvacuationState(
    val activePlan: EvacuationPlan?,
    val activeAlert: DisasterAlert?,
    val primaryRoute: SafeRoute?,
    val alternateRoute: SafeRoute?,
    val isPrimaryBlocked: Boolean,
    val effectiveRoute: SafeRoute?,
    val effectiveAssemblyPoint: AssemblyPoint?,
    val activeBlockedPaths: List<BlockedPath>
)

object EvacuationStateResolver {

    fun resolve(
        activeAlerts: List<DisasterAlert>,
        evacuationPlans: List<EvacuationPlan>,
        assemblyPoints: List<AssemblyPoint>,
        safeRoutes: List<SafeRoute>,
        blockedPaths: List<BlockedPath>
    ): ActiveEvacuationState {
        val activeAlert = activeAlerts.firstOrNull { it.isActive }
        val activePlan = evacuationPlans.firstOrNull { it.isActive || (activeAlert != null && it.disasterType == activeAlert.disasterType) }
            ?: evacuationPlans.firstOrNull()

        val primaryRoute = safeRoutes.firstOrNull { it.routeId == activePlan?.primaryRouteId }
            ?: safeRoutes.firstOrNull()
        val alternateRoute = safeRoutes.firstOrNull { it.routeId == activePlan?.alternateRouteId }
            ?: safeRoutes.getOrNull(1)

        val activeBlockedPaths = blockedPaths.filter { path ->
            activePlan?.blockedPathIds?.contains(path.pathId) == true || path.pathId == "blocked-01"
        }

        val isPrimaryBlocked = activeBlockedPaths.isNotEmpty() || (primaryRoute?.isBlocked == true)

        val effectiveRoute = when {
            !isPrimaryBlocked && primaryRoute != null -> primaryRoute
            alternateRoute != null -> alternateRoute
            else -> primaryRoute
        }

        val effectiveAssemblyPoint = assemblyPoints.firstOrNull { it.pointId == effectiveRoute?.targetAssemblyPointId }
            ?: assemblyPoints.firstOrNull { it.pointId == activePlan?.primaryAssemblyPointId }
            ?: assemblyPoints.firstOrNull()

        return ActiveEvacuationState(
            activePlan = activePlan,
            activeAlert = activeAlert,
            primaryRoute = primaryRoute,
            alternateRoute = alternateRoute,
            isPrimaryBlocked = isPrimaryBlocked,
            effectiveRoute = effectiveRoute,
            effectiveAssemblyPoint = effectiveAssemblyPoint,
            activeBlockedPaths = activeBlockedPaths
        )
    }
}
