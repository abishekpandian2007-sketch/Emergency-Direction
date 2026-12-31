package com.team.emergencydirection

import com.team.emergencydirection.model.RollCallSummary
import com.team.emergencydirection.model.StudentRollCallItem
import com.team.emergencydirection.model.StudentSafetyStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class EmergencyContactsAndRollCallTest {

    @Test
    fun testRollCallTriageCounting() {
        val students = listOf(
            StudentRollCallItem("1", "Asha Sharma", "class-10a", StudentSafetyStatus.SAFE, "11:42 AM", "Area B"),
            StudentRollCallItem("2", "Rohan Verma", "class-10a", StudentSafetyStatus.SAFE, "11:45 AM", "Area B"),
            StudentRollCallItem("3", "Kiran Patel", "class-10a", StudentSafetyStatus.MISSING, null, "Area B"),
            StudentRollCallItem("4", "Meena Joshi", "class-10a", StudentSafetyStatus.INJURED, "11:48 AM", "Area B")
        )

        val safeCount = students.count { it.status == StudentSafetyStatus.SAFE }
        val missingCount = students.count { it.status == StudentSafetyStatus.MISSING }
        val injuredCount = students.count { it.status == StudentSafetyStatus.INJURED }

        val summary = RollCallSummary(
            classId = "class-10a",
            className = "Grade 10-A",
            safeCount = safeCount,
            missingCount = missingCount,
            injuredCount = injuredCount,
            totalStudents = students.size
        )

        assertEquals(2, summary.safeCount)
        assertEquals(1, summary.missingCount)
        assertEquals(1, summary.injuredCount)
        assertEquals(4, summary.totalStudents)
    }
}
