package com.team.emergencydirection

import com.team.emergencydirection.model.EvacuationStateResolver

/**
 * Native iOS Entry Helper.
 * Exposes shared KMP State Resolution Engine and Repositories to SwiftUI.
 */
class SharedIosStateProvider {
    val resolver = EvacuationStateResolver
}
