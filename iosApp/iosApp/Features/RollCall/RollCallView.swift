import SwiftUI
import Shared

struct RollCallView: View {
    var body: some View {
        List {
            Section(header: Text("Grade 10-A Attendance Summary")) {
                HStack {
                    VStack {
                        Text("SAFE").font(.caption2).fontWeight(.bold).foregroundColor(.green)
                        Text("2").font(.title).fontWeight(.bold)
                    }
                    Spacer()
                    VStack {
                        Text("MISSING").font(.caption2).fontWeight(.bold).foregroundColor(.orange)
                        Text("1").font(.title).fontWeight(.bold)
                    }
                    Spacer()
                    VStack {
                        Text("INJURED").font(.caption2).fontWeight(.bold).foregroundColor(.red)
                        Text("1").font(.title).fontWeight(.bold)
                    }
                }
                .padding(.vertical, 8)
            }

            Section(header: Text("Student Roster")) {
                HStack {
                    Text("Asha Sharma").font(.subheadline).fontWeight(.bold)
                    Spacer()
                    Text("SAFE").font(.caption).fontWeight(.bold).foregroundColor(.green)
                }
                HStack {
                    Text("Rohan Verma").font(.subheadline).fontWeight(.bold)
                    Spacer()
                    Text("SAFE").font(.caption).fontWeight(.bold).foregroundColor(.green)
                }
                HStack {
                    Text("Kiran Patel").font(.subheadline).fontWeight(.bold)
                    Spacer()
                    Text("MISSING").font(.caption).fontWeight(.bold).foregroundColor(.orange)
                }
                HStack {
                    Text("Meena Joshi").font(.subheadline).fontWeight(.bold)
                    Spacer()
                    Text("INJURED").font(.caption).fontWeight(.bold).foregroundColor(.red)
                }
            }
        }
        .listStyle(GroupedListStyle())
        .navigationTitle("Teacher Roll Call")
    }
}
