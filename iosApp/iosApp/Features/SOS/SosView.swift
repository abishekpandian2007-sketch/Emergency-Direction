import SwiftUI
import Shared

struct SosView: View {
    @State private var showConfirm = false
    @State private var sosSent = false

    var body: some View {
        VStack(spacing: 24) {
            Text("EMERGENCY SOS COMMAND")
                .font(.caption)
                .fontWeight(.bold)
                .foregroundColor(.red)

            Text("Direct Alert to Teachers & Admins")
                .font(.title3)
                .fontWeight(.bold)

            Button(action: {
                showConfirm = true
            }) {
                ZStack {
                    Circle()
                        .fill(Color.red)
                        .frame(width: 160, height: 160)
                    Text("HOLD 3S\nFOR SOS")
                        .font(.headline)
                        .fontWeight(.black)
                        .foregroundColor(.white)
                        .multilineTextAlignment(.center)
                }
            }

            if sosSent {
                Text("SOS Distress Alert Dispatched to Springfield Teachers & Admins.")
                    .font(.caption)
                    .fontWeight(.bold)
                    .foregroundColor(.red)
                    .padding()
                    .background(Color.red.opacity(0.1))
                    .cornerRadius(12)
            }

            Spacer()

            Button(action: {
                if let url = URL(string: "tel://112") {
                    UIApplication.shared.open(url)
                }
            }) {
                Text("CALL 112 EMERGENCY SERVICES")
                    .font(.headline)
                    .fontWeight(.bold)
                    .foregroundColor(.white)
                    .frame(maxWidth: .infinity)
                    .frame(height: 50)
                    .background(Color.red)
                    .cornerRadius(14)
            }
            .padding(.horizontal)
        }
        .padding()
        .alert(isPresented: $showConfirm) {
            Alert(
                title: Text("Confirm Emergency SOS Dispatch"),
                message: Text("Are you sure you want to send a high-priority distress signal?"),
                primaryButton: .destructive(Text("Confirm SOS")) {
                    sosSent = true
                },
                secondaryButton: .cancel()
            )
        }
    }
}
