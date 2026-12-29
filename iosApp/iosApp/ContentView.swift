import SwiftUI
import Shared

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
            NavigationView {
                TabView {
                    HomeView(user: user)
                        .tabItem {
                            Label("Home", systemImage: "house.fill")
                        }

                    AlertsView()
                        .tabItem {
                            Label("Alerts", systemImage: "exclamationmark.triangle.fill")
                        }

                    CampusMapView()
                        .tabItem {
                            Label("Map", systemImage: "map.fill")
                        }

                    SosView()
                        .tabItem {
                            Label("SOS", systemImage: "sos.circle.fill")
                        }

                    AdminPanelView()
                        .tabItem {
                            Label("More", systemImage: "ellipsis.circle.fill")
                        }
                }
                .accentColor(Color(red: 0.06, green: 0.14, blue: 0.25))
            }
        } else {
            SignInView(onSignInSuccess: { user in
                currentUser = user
            })
        }
    }
}
