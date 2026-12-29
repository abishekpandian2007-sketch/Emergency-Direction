import SwiftUI
import Shared

struct EmergencyKitView: View {
    @State private var items = [
        "First Aid Kit & Prescription Medicines",
        "Emergency Whistle",
        "Bottled Drinking Water (1L)",
        "High-Energy Non-Perishable Snacks",
        "Flashlight with Extra Batteries",
        "Student Identity Card & Emergency Contacts",
        "Warm Jacket & Waterproof Poncho"
    ]

    var body: some View {
        List {
            Section(header: Text("EVACUATION KIT CHECKLIST").font(.caption).fontWeight(.bold)) {
                ForEach(items, id: \.self) { item in
                    HStack {
                        Image(systemName: "checkmark.seal.fill").foregroundColor(.blue)
                        Text(item).font(.subheadline)
                    }
                }
            }
        }
        .listStyle(GroupedListStyle())
        .navigationTitle("Emergency Kit")
    }
}
