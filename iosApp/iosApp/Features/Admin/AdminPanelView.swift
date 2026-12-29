import SwiftUI
import Shared

struct AdminPanelView: View {
    var body: some View {
        List {
            Section(header: Text("ADMIN COMMAND HUB")) {
                NavigationLink(destination: Text("User Management Screen")) {
                    Label("Users & Roles Management", systemImage: "person.3.fill")
                }
                NavigationLink(destination: Text("Class Management Screen")) {
                    Label("Classes & Roster Setup", systemImage: "rectangle.3.group.fill")
                }
                NavigationLink(destination: Text("CSV Import Tool")) {
                    Label("CSV Bulk User Import", systemImage: "doc.badge.plus")
                }
                NavigationLink(destination: Text("Assembly Points")) {
                    Label("CORS Assembly Points", systemImage: "location.circle.fill")
                }
                NavigationLink(destination: Text("Evacuation Plans")) {
                    Label("Evacuation Plans & Rerouting", systemImage: "map.fill")
                }
            }
        }
        .listStyle(GroupedListStyle())
        .navigationTitle("Admin Command Hub")
    }
}
