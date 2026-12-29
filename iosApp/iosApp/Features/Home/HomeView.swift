import SwiftUI
import Shared

struct HomeView: View {
    var user: User
    @State private var activeAlert: DisasterAlert? = null
    @State private var effectiveRoute: SafeRoute? = null
    @State private var assignedPoint: AssemblyPoint? = null

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                // High Contrast Wayfinding Hero Card
                VStack(alignment: .leading, spacing: 12) {
                    HStack {
                        Text(activeAlert != nil ? "EVACUATION IN PROGRESS" : "CAMPUS ALL CLEAR")
                            .font(.caption2)
                            .fontWeight(.black)
                            .padding(.horizontal, 8)
                            .padding(.vertical, 4)
                            .background(activeAlert != nil ? Color.red : Color.green)
                            .foregroundColor(.white)
                            .cornerRadius(6)

                        Spacer()

                        Text(user.classId ?? "Grade 10-A")
                            .font(.caption)
                            .fontWeight(.bold)
                            .foregroundColor(.white.opacity(0.8))
                    }

                    if let alert = activeAlert {
                        Text("TARGET DESTINATION")
                            .font(.caption2)
                            .fontWeight(.bold)
                            .foregroundColor(.white.opacity(0.7))

                        HStack {
                            Text(assignedPoint?.name ?? "South Auditorium Area B")
                                .font(.title)
                                .fontWeight(.black)
                                .foregroundColor(.white)
                            Spacer()
                            Image(systemName: "arrow.right.circle.fill")
                                .font(.title)
                                .foregroundColor(.white)
                        }

                        Text("\(effectiveRoute?.distanceMeters ?? 240) meters · \(effectiveRoute?.estimatedMinutes ?? 4) min walk")
                            .font(.subheadline)
                            .fontWeight(.bold)
                            .foregroundColor(.white.opacity(0.9))

                        NavigationLink(destination: CampusMapView()) {
                            Text("START EVACUATION ➔")
                                .font(.headline)
                                .fontWeight(.black)
                                .foregroundColor(.red)
                                .frame(maxWidth: .infinity)
                                .frame(height: 52)
                                .background(Color.white)
                                .cornerRadius(14)
                        }
                        .padding(.top, 8)
                    } else {
                        Text("Springfield High Campus Safe")
                            .font(.title2)
                            .fontWeight(.black)
                            .foregroundColor(.white)

                        Text("Next Scheduled Evacuation Drill: Thursday at 02:30 PM")
                            .font(.caption)
                            .foregroundColor(.white.opacity(0.8))
                    }
                }
                .padding(20)
                .background(activeAlert != nil ? Color.red : Color(red: 0.06, green: 0.14, blue: 0.25))
                .cornerRadius(24)

                // Map Preview Card
                VStack(alignment: .leading, spacing: 8) {
                    Text("EVACUATION MAP PREVIEW")
                        .font(.caption2)
                        .fontWeight(.bold)
                        .foregroundColor(.secondary)

                    ZStack {
                        RoundedRectangle(cornerRadius: 16)
                            .fill(Color(UIColor.secondarySystemBackground))
                            .frame(height: 140)

                        HStack {
                            Circle().fill(Color.blue).frame(width: 14, height: 14)
                            Rectangle().fill(Color.green).frame(height: 4)
                            Circle().fill(Color.green).frame(width: 16, height: 16)
                        }
                        .padding(.horizontal, 40)
                    }
                }

                // Vertical Stepper
                VStack(alignment: .leading, spacing: 10) {
                    Text("STEP-BY-STEP EVACUATION GUIDANCE")
                        .font(.caption2)
                        .fontWeight(.bold)
                        .foregroundColor(.secondary)

                    HStack {
                        Circle().fill(Color(red: 0.06, green: 0.14, blue: 0.25)).frame(width: 24, height: 24)
                            .overlay(Text("1").font(.caption).fontWeight(.bold).foregroundColor(.white))
                        Text("Proceed via Science Block Corridor")
                            .font(.subheadline)
                    }
                    HStack {
                        Circle().fill(Color(red: 0.06, green: 0.14, blue: 0.25)).frame(width: 24, height: 24)
                            .overlay(Text("2").font(.caption).fontWeight(.bold).foregroundColor(.white))
                        Text("Report directly to South Auditorium Area B")
                            .font(.subheadline)
                    }
                    HStack {
                        Circle().fill(Color(red: 0.06, green: 0.14, blue: 0.25)).frame(width: 24, height: 24)
                            .overlay(Text("3").font(.caption).fontWeight(.bold).foregroundColor(.white))
                        Text("Check in with coordinator upon arrival")
                            .font(.subheadline)
                    }
                }

                // Asymmetric Action Tiles
                HStack(spacing: 12) {
                    NavigationLink(destination: EmergencyKitView()) {
                        VStack(alignment: .leading) {
                            Text("EMERGENCY KIT")
                                .font(.caption)
                                .fontWeight(.black)
                                .foregroundColor(.white)
                            Text("7-Item Checklist")
                                .font(.caption2)
                                .foregroundColor(.white.opacity(0.8))
                        }
                        .padding(14)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(Color(red: 0.06, green: 0.14, blue: 0.25))
                        .cornerRadius(14)
                    }

                    NavigationLink(destination: FirstAidView()) {
                        VStack(alignment: .leading) {
                            Text("FIRST AID")
                                .font(.caption)
                                .fontWeight(.black)
                                .foregroundColor(.primary)
                            Text("Offline Guide")
                                .font(.caption2)
                                .foregroundColor(.secondary)
                        }
                        .padding(14)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(Color(UIColor.secondarySystemBackground))
                        .cornerRadius(14)
                    }
                }
            }
            .padding()
        }
    }
}
