package com.team.emergencydirection.domain.usecase

import com.team.emergencydirection.model.ActiveEvacuationState
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.EvacuationStateResolver
import com.team.emergencydirection.model.SafeRoute

/**
 * Domain UseCase wrapping EvacuationStateResolver for Single Source of Truth resolution.
 */
class ResolveEvacuationStateUseCase {
    operator fun invoke(
        alerts: List<DisasterAlert>,
        plans: List<EvacuationPlan>,
        assemblyPoints: List<AssemblyPoint>,
        safeRoutes: List<SafeRoute>,
        blockedPaths: List<BlockedPath>
    ): ActiveEvacuationState {
        return EvacuationStateResolver.resolve(alerts, plans, assemblyPoints, safeRoutes, blockedPaths)
    }
}
