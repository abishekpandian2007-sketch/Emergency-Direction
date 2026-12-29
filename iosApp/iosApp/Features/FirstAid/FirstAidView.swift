import SwiftUI
import Shared

struct FirstAidView: View {
    var body: some View {
        List {
            Section(header: Text("Adult CPR (Adults Only)").font(.caption).fontWeight(.bold).foregroundColor(.red)) {
                Text("1. Check responsiveness and call 112.")
                Text("2. Place hands on center of chest.")
                Text("3. Push hard and fast (100-120 bpm).")
            }

            Section(header: Text("Bleeding Management")) {
                Text("1. Apply firm direct pressure with clean cloth.")
                Text("2. Keep pressure continuous until medical help arrives.")
            }

            Section(header: Text("Child CPR & Choking (TO BE VERIFIED)").font(.caption).fontWeight(.bold).foregroundColor(.orange)) {
                Text("Instructions marked TO BE VERIFIED by medical desk.")
            }
        }
        .listStyle(GroupedListStyle())
        .navigationTitle("Offline First Aid")
    }
}
