import SwiftUI
import Shared

struct AlertsView: View {
    var body: some View {
        List {
            Section(header: Text("CAMPUS EMERGENCY NOTICES").font(.caption).fontWeight(.bold).foregroundColor(.red)) {
                VStack(alignment: .leading, spacing: 6) {
                    HStack {
                        Text("RED ALERT")
                            .font(.caption2)
                            .fontWeight(.bold)
                            .padding(.horizontal, 6)
                            .padding(.vertical, 2)
                            .background(Color.red)
                            .foregroundColor(.white)
                            .cornerRadius(4)
                        Spacer()
                        Text("11:40 AM").font(.caption).foregroundColor(.secondary)
                    }
                    Text("Flash Flood Evacuation Warning")
                        .font(.headline)
                        .fontWeight(.bold)
                    Text("Rising water levels near Riverside District. Evacuate to higher ground immediately.")
                        .font(.caption)
                        .foregroundColor(.secondary)
                }
                .padding(.vertical, 6)
            }
        }
        .listStyle(GroupedListStyle())
        .navigationTitle("Disaster Alerts")
    }
}
