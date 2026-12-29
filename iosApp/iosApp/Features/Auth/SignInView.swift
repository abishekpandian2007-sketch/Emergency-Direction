import SwiftUI
import Shared

struct SignInView: View {
    @State private var email = ""
    @State private var password = ""
    @State private var isPasswordVisible = false
    @State private var errorMessage: String? = null
    var onSignInSuccess: (User) -> Void

    var body: some View {
        VStack(spacing: 20) {
            Spacer()

            // Concept A Logo Badge
            ZStack {
                Circle()
                    .fill(Color.blue.opacity(0.15))
                    .frame(width: 80, height: 80)
                Text("ED")
                    .font(.system(size: 28, weight: .black))
                    .foregroundColor(.blue)
            }

            Text("EMERGENCY DIRECTION")
                .font(.caption)
                .fontWeight(.black)
                .foregroundColor(.red)
                .tracking(1.5)

            Text("School Evacuation Command Portal")
                .font(.title3)
                .fontWeight(.bold)
                .multilineTextAlignment(.center)

            Text("Only pre-registered accounts authorized to log in.")
                .font(.caption)
                .foregroundColor(.secondary)

            VStack(spacing: 12) {
                TextField("School Email Address", text: $email)
                    .textFieldStyle(RoundedBorderTextFieldStyle())
                    .keyboardType(.emailAddress)
                    .autocapitalization(.none)

                SecureField("Password", text: $password)
                    .textFieldStyle(RoundedBorderTextFieldStyle())
            }
            .padding(.horizontal)

            if let err = errorMessage {
                Text(err)
                    .font(.caption)
                    .fontWeight(.bold)
                    .foregroundColor(.red)
                    .padding(8)
                    .background(Color.red.opacity(0.1))
                    .cornerRadius(8)
            }

            Button(action: {
                // Submit credentials to Shared KMP FirebaseAuthRepository
                let repo = FirebaseAuthRepository()
                repo.signInWithEmailAndPassword(email: email, password: password) { result, err in
                    if let user = result {
                        onSignInSuccess(user)
                    } else {
                        errorMessage = err?.localizedDescription ?? "This account isn't registered with your school. Contact your administrator."
                    }
                }
            }) {
                Text("Sign In to System")
                    .font(.headline)
                    .fontWeight(.bold)
                    .foregroundColor(.white)
                    .frame(maxWidth: .infinity)
                    .frame(height: 50)
                    .background(Color.blue)
                    .cornerRadius(14)
            }
            .padding(.horizontal)

            HStack {
                Rectangle().frame(height: 1).foregroundColor(.gray.opacity(0.3))
                Text("or").font(.caption).foregroundColor(.secondary)
                Rectangle().frame(height: 1).foregroundColor(.gray.opacity(0.3))
            }
            .padding(.horizontal)

            Button(action: {
                // Sign in with Google Credential Manager handler
            }) {
                HStack {
                    Image(systemName: "g.circle.fill")
                        .font(.title3)
                    Text("Continue with Google")
                        .font(.subheadline)
                        .fontWeight(.bold)
                }
                .foregroundColor(.primary)
                .frame(maxWidth: .infinity)
                .frame(height: 48)
                .background(Color(UIColor.secondarySystemBackground))
                .cornerRadius(12)
            }
            .padding(.horizontal)

            Spacer()

            // Emergency Help Box
            VStack(spacing: 8) {
                Text("EMERGENCY HELP")
                    .font(.caption2)
                    .fontWeight(.black)
                    .foregroundColor(.blue)

                HStack(spacing: 12) {
                    Button(action: {
                        if let url = URL(string: "tel://112") {
                            UIApplication.shared.open(url)
                        }
                    }) {
                        Text("CALL 112")
                            .font(.caption)
                            .fontWeight(.bold)
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .frame(height: 40)
                            .background(Color.red)
                            .cornerRadius(10)
                    }

                    NavigationLink(destination: FirstAidView()) {
                        Text("Offline First Aid")
                            .font(.caption)
                            .fontWeight(.bold)
                            .foregroundColor(.blue)
                            .frame(maxWidth: .infinity)
                            .frame(height: 40)
                            .background(Color.blue.opacity(0.1))
                            .cornerRadius(10)
                    }
                }
            }
            .padding()
            .background(Color(UIColor.secondarySystemBackground))
            .cornerRadius(16)
            .padding(.horizontal)
        }
    }
}
