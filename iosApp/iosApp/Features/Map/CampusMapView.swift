import SwiftUI
import Shared

struct CampusMapView: View {
    @State private var isSafe = false

    var body: some View {
        VStack(spacing: 0) {
            // Guidance Banner
            VStack(alignment: .leading, spacing: 4) {
                Text("NEXT: Proceed 40m East towards Main Exit Gate A")
                    .font(.subheadline)
                    .fontWeight(.bold)
                    .foregroundColor(.white)
                Text("180m remaining · 3 min walk to Area B")
                    .font(.caption)
                    .foregroundColor(.white.opacity(0.8))
            }
            .padding()
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Color(red: 0.06, green: 0.14, blue: 0.25))

            // Map Area Canvas Placeholder
            ZStack {
                Color(UIColor.systemGroupedBackground)
                VStack {
                    Text("CAMPUS EVACUATION CANVAS MAP")
                        .font(.caption)
                        .fontWeight(.bold)
                        .foregroundColor(.secondary)
                    HStack(spacing: 20) {
                        Label("You (Halo)", systemImage: "person.fill").font(.caption).foregroundColor(.blue)
                        Label("Area B", systemImage: "flag.fill").font(.caption).foregroundColor(.green)
                    }
                }
            }

            // Bottom Action Bar
            HStack(spacing: 12) {
                Button(action: { isSafe = true }) {
                    Text(isSafe ? "SAFELY ACCOUNTED ✅" : "I AM SAFE")
                        .font(.headline)
                        .fontWeight(.bold)
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 50)
                        .background(isSafe ? Color.green : Color(red: 0.05, green: 0.48, blue: 0.32))
                        .cornerRadius(14)
                }

                NavigationLink(destination: SosView()) {
                    Text("I NEED HELP 🚨")
                        .font(.headline)
                        .fontWeight(.bold)
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 50)
                        .background(Color.red)
                        .cornerRadius(14)
                }
            }
            .padding()
            .background(Color(UIColor.systemBackground))
        }
        .navigationTitle("Campus Navigation Map")
    }
}
