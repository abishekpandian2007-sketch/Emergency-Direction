import SwiftUI
import Shared

/**
 * Root SwiftUI Content View binding directly to Shared KMP State.
 */
struct ContentView: View {
    @State private var currentUser: User? = User(
        uid: "stu-101",
        email: "asha.student@school.edu",
        name: "Asha Sharma",
        role: UserRole.student,
        schoolId: "school-springfield-01",
        classId: "class-10a",
        assignedAssemblyPointId: "point-south-auditorium",
        isDisabled: false
    )

    var body: some View {
        if let user = currentUser {
            AppNavigationView(user: user)
        } else {
            SignInView(onSignInSuccess: { user in
                currentUser = user
            })
        }
    }
}
