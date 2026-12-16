import SwiftUI

struct ContentView: View {
    @State private var test = ""

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Fix Button")
                    .font(.largeTitle.bold())

                card("Set up", """
                1. Settings > General > Keyboard > Keyboards > Add New Keyboard > Fix Button.
                2. Tap Fix Button in that list and turn on Allow Full Access. It is needed to reach Google Gemini.
                3. Copy your Gemini API key anywhere (Notes, for example).
                4. In any app, switch to Fix Button with the globe key, then tap Paste key.
                """)

                card("Use", """
                1. Type your message with your normal keyboard.
                2. Tap the globe key and choose Fix Button.
                3. Pick Normal, Rewrite or Flirty, then tap Fix.
                4. Read the result, switch back with the globe key and send.
                """)

                Text("Try it here")
                    .font(.headline)
                TextField("Type a message to test", text: $test, axis: .vertical)
                    .lineLimit(3...6)
                    .padding(12)
                    .background(Color(.secondarySystemBackground))
                    .clipShape(RoundedRectangle(cornerRadius: 12))

                Text("Text is sent to Google Gemini only when you tap Fix. Do not use it for passwords, OTPs or bank details. The keyboard can only see the text of the current message box, and not in password fields.")
                    .font(.footnote)
                    .foregroundStyle(.secondary)
            }
            .padding(20)
        }
    }

    private func card(_ title: String, _ body: String) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title).font(.headline)
            Text(body)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(Color(.secondarySystemBackground))
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }
}
