import SwiftUI
import Shared

/**
 * iOS Native Navigation Container using SwiftUI TabView and NavigationStack.
 */
struct AppNavigationView: View {
    var user: User

    var body: some View {
        NavigationStack {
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
            .accentColor(WayfindingTheme.navy)
        }
    }
}
