import SwiftUI

/**
 * iOS Native Custom SOS Circular Trigger Button with Progress Ring.
 */
struct CustomSosButton: View {
    var onSosTriggered: () -> Void
    @State private var isHolding = false
    @State private var progress: CGFloat = 0.0
    @State private var timer: Timer? = nil

    var body: some View {
        VStack {
            ZStack {
                Circle()
                    .stroke(Color.red.opacity(0.3), lineWidth: 10)
                    .frame(width: 170, height: 170)

                Circle()
                    .trim(from: 0.0, to: progress)
                    .stroke(Color.red, style: StrokeStyle(lineWidth: 10, lineCap: .round))
                    .rotationEffect(.degrees(-90))
                    .frame(width: 170, height: 170)
                    .animation(.linear(duration: 0.1), value: progress)

                Circle()
                    .fill(WayfindingTheme.emergencyRed)
                    .frame(width: 150, height: 150)

                VStack(spacing: 4) {
                    Text("PRESS & HOLD")
                        .font(.caption2)
                        .fontWeight(.black)
                        .foregroundColor(.white.opacity(0.8))
                    Text("3s FOR SOS")
                        .font(.headline)
                        .fontWeight(.black)
                        .foregroundColor(.white)
                }
            }
            .scaleEffect(isHolding ? 0.95 : 1.0)
            .gesture(
                DragGesture(minimumDistance: 0)
                    .onChanged { _ in
                        if !isHolding {
                            isHolding = true
                            progress = 0.0
                            timer = Timer.scheduledTimer(withTimeInterval: 0.1, repeats: true) { _ in
                                progress += 1.0 / 30.0
                                if progress >= 1.0 {
                                    timer?.invalidate()
                                    onSosTriggered()
                                    isHolding = false
                                    progress = 0.0
                                }
                            }
                        }
                    }
                    .onEnded { _ in
                        timer?.invalidate()
                        isHolding = false
                        progress = 0.0
                    }
            )
        }
    }
}
