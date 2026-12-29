package com.team.emergencydirection.repository

import com.team.emergencydirection.model.RollCallSummary
import com.team.emergencydirection.model.StudentRollCallItem
import com.team.emergencydirection.model.StudentSafetyStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeRollCallRepository : RollCallRepository {

    private val studentList = MutableStateFlow(
        listOf(
            StudentRollCallItem(
                studentUid = "stu-101",
                studentName = "Asha Sharma",
                classId = "class-10a",
                status = StudentSafetyStatus.SAFE,
                lastCheckInTime = "11:42 AM",
                assignedAssemblyPoint = "North Field Area A"
            ),
            StudentRollCallItem(
                studentUid = "stu-102",
                studentName = "Rohan Verma",
                classId = "class-10a",
                status = StudentSafetyStatus.SAFE,
                lastCheckInTime = "11:45 AM",
                assignedAssemblyPoint = "North Field Area A"
            ),
            StudentRollCallItem(
                studentUid = "stu-103",
                studentName = "Kiran Patel",
                classId = "class-10a",
                status = StudentSafetyStatus.MISSING,
                lastCheckInTime = null,
                assignedAssemblyPoint = "North Field Area A"
            ),
            StudentRollCallItem(
                studentUid = "stu-104",
                studentName = "Meena Joshi",
                classId = "class-10a",
                status = StudentSafetyStatus.INJURED,
                lastCheckInTime = "11:48 AM",
                assignedAssemblyPoint = "South Auditorium Area B"
            )
        )
    )

    override fun getRollCallSummary(schoolId: String, classId: String): Flow<RollCallSummary> {
        val list = studentList.value
        val summary = RollCallSummary(
            classId = classId,
            className = "Grade 10-A",
            safeCount = list.count { it.status == StudentSafetyStatus.SAFE },
            missingCount = list.count { it.status == StudentSafetyStatus.MISSING },
            injuredCount = list.count { it.status == StudentSafetyStatus.INJURED },
            totalStudents = list.size
        )
        return MutableStateFlow(summary).asStateFlow()
    }

    override fun getStudentRollCallList(schoolId: String, classId: String): Flow<List<StudentRollCallItem>> {
        return studentList.asStateFlow()
    }

    override suspend fun updateStudentSafetyStatus(
        schoolId: String,
        classId: String,
        studentUid: String,
        status: StudentSafetyStatus
    ): Result<Unit> {
        val updated = studentList.value.map { item ->
            if (item.studentUid == studentUid) {
                item.copy(
                    status = status,
                    lastCheckInTime = "Just Now"
                )
            } else item
        }
        studentList.value = updated
        return Result.success(Unit)
    }

    override suspend fun broadcastCheckInRequest(schoolId: String, classId: String): Result<Unit> {
        return Result.success(Unit)
    }
}
