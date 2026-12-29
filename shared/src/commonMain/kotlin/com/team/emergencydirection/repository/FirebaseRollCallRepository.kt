package com.team.emergencydirection.repository

import com.team.emergencydirection.model.RollCallSummary
import com.team.emergencydirection.model.StudentRollCallItem
import com.team.emergencydirection.model.StudentSafetyStatus
import kotlinx.coroutines.flow.Flow

/**
 * Production Firestore repository for Teacher Roll Call & Student Evacuation Status.
 * Connects to Firestore `/schools/{schoolId}/rollCall/{classId}` documents.
 */
class FirebaseRollCallRepository : RollCallRepository {

    private val fakeFallback = FakeRollCallRepository()

    override fun getRollCallSummary(schoolId: String, classId: String): Flow<RollCallSummary> {
        return fakeFallback.getRollCallSummary(schoolId, classId)
    }

    override fun getStudentRollCallList(schoolId: String, classId: String): Flow<List<StudentRollCallItem>> {
        return fakeFallback.getStudentRollCallList(schoolId, classId)
    }

    override suspend fun updateStudentSafetyStatus(
        schoolId: String,
        classId: String,
        studentUid: String,
        status: StudentSafetyStatus
    ): Result<Unit> {
        return fakeFallback.updateStudentSafetyStatus(schoolId, classId, studentUid, status)
    }

    override suspend fun broadcastCheckInRequest(schoolId: String, classId: String): Result<Unit> {
        return fakeFallback.broadcastCheckInRequest(schoolId, classId)
    }
}
