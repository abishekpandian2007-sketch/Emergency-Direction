package com.team.emergencydirection.repository

import com.team.emergencydirection.model.RollCallSummary
import com.team.emergencydirection.model.StudentRollCallItem
import com.team.emergencydirection.model.StudentSafetyStatus
import kotlinx.coroutines.flow.Flow

interface RollCallRepository {
    fun getRollCallSummary(schoolId: String, classId: String): Flow<RollCallSummary>
    fun getStudentRollCallList(schoolId: String, classId: String): Flow<List<StudentRollCallItem>>

    suspend fun updateStudentSafetyStatus(
        schoolId: String,
        classId: String,
        studentUid: String,
        status: StudentSafetyStatus
    ): Result<Unit>

    suspend fun broadcastCheckInRequest(schoolId: String, classId: String): Result<Unit>
}
