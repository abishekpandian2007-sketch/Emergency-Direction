package com.team.emergencydirection.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QueuedAction(
    val id: String,
    val actionType: String, // "ROLL_CALL_UPDATE", "SOS_TRIGGER", "PATH_BLOCKED"
    val payloadDescription: String,
    val timestamp: String = "Just Now",
    val status: String = "Not Sent Yet (Queued Offline)"
)

/**
 * Offline Action Queue Manager.
 * Stores actions performed offline and displays "Not Sent Yet (Queued Offline)" badges
 * until connection is restored and synchronized with Firestore.
 */
class OfflineActionQueue {

    private val _queuedActions = MutableStateFlow<List<QueuedAction>>(emptyList())
    val queuedActions: StateFlow<List<QueuedAction>> = _queuedActions.asStateFlow()

    fun enqueue(actionType: String, description: String) {
        val action = QueuedAction(
            id = "queue-${description.hashCode()}",
            actionType = actionType,
            payloadDescription = description
        )
        _queuedActions.value = _queuedActions.value + action
    }

    fun clearQueue() {
        _queuedActions.value = emptyList()
    }
}
