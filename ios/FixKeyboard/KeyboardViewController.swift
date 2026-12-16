import UIKit

final class KeyboardViewController: UIInputViewController {
    private let defaults = UserDefaults.standard
    private let status = UILabel()
    private let modes = UISegmentedControl(items: Mode.allCases.map { $0.label })
    private let fixButton = UIButton(type: .system)
    private let spinner = UIActivityIndicatorView(style: .medium)
    private var busy = false

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = UIColor(red: 0.96, green: 0.96, blue: 0.95, alpha: 1)

        status.font = .systemFont(ofSize: 13)
        status.textColor = .darkGray
        status.textAlignment = .center
        status.numberOfLines = 2
        status.text = "Type first, then tap Fix"

        let saved = defaults.string(forKey: "mode") ?? Mode.normal.rawValue
        modes.selectedSegmentIndex = Mode.allCases.firstIndex { $0.rawValue == saved } ?? 0
        modes.addTarget(self, action: #selector(modeChanged), for: .valueChanged)

        var fixConfig = UIButton.Configuration.filled()
        fixConfig.title = "Fix my text"
        fixConfig.baseBackgroundColor = UIColor(red: 0.2, green: 0.25, blue: 0.79, alpha: 1)
        fixConfig.cornerStyle = .capsule
        fixButton.configuration = fixConfig
        fixButton.addTarget(self, action: #selector(fixTapped), for: .touchUpInside)
        spinner.hidesWhenStopped = true
        spinner.color = .white
        spinner.translatesAutoresizingMaskIntoConstraints = false
        fixButton.addSubview(spinner)
        NSLayoutConstraint.activate([
            spinner.centerYAnchor.constraint(equalTo: fixButton.centerYAnchor),
            spinner.trailingAnchor.constraint(equalTo: fixButton.trailingAnchor, constant: -20),
        ])

        let globe = smallButton("Switch", #selector(noop))
        globe.addTarget(self, action: #selector(handleInputModeList(from:with:)),
                        for: .allTouchEvents)
        let pasteKey = smallButton("Paste key", #selector(pasteKeyTapped))
        let pasteWords = smallButton("Paste words", #selector(pasteWordsTapped))
        let row = UIStackView(arrangedSubviews: [globe, pasteKey, pasteWords])
        row.distribution = .fillEqually
        row.spacing = 8

        let stack = UIStackView(arrangedSubviews: [status, modes, fixButton, row])
        stack.axis = .vertical
        stack.spacing = 10
        stack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(stack)

        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: view.topAnchor, constant: 10),
            stack.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 12),
            stack.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -12),
            stack.bottomAnchor.constraint(lessThanOrEqualTo: view.bottomAnchor, constant: -8),
            fixButton.heightAnchor.constraint(equalToConstant: 48),
            row.heightAnchor.constraint(equalToConstant: 40),
            view.heightAnchor.constraint(equalToConstant: 200),
        ])
    }

    private func smallButton(_ title: String, _ action: Selector) -> UIButton {
        var config = UIButton.Configuration.tinted()
        config.title = title
        config.cornerStyle = .capsule
        config.baseForegroundColor = .black
        config.baseBackgroundColor = .gray
        let button = UIButton(configuration: config)
        if action != #selector(noop) {
            button.addTarget(self, action: action, for: .touchUpInside)
        }
        return button
    }

    @objc private func noop() { }

    private var selectedMode: Mode { Mode.allCases[max(0, modes.selectedSegmentIndex)] }

    @objc private func modeChanged() {
        defaults.set(selectedMode.rawValue, forKey: "mode")
    }

    // MARK: Settings (copied from the clipboard, because the keyboard cannot type into its own fields)

    @objc private func pasteKeyTapped() {
        guard hasFullAccess else { return show("Turn on Allow Full Access first") }
        let value = UIPasteboard.general.string?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        guard value.count > 20, !value.contains(" ") else {
            return show("Copy your Gemini key first, then tap Paste key")
        }
        defaults.set(value, forKey: "key")
        UIPasteboard.general.string = ""
        show("Key saved and cleared from the clipboard")
    }

    @objc private func pasteWordsTapped() {
        guard hasFullAccess else { return show("Turn on Allow Full Access first") }
        let value = UIPasteboard.general.string?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        defaults.set(value, forKey: "words")
        show(value.isEmpty ? "My words cleared" : "My words saved")
    }

    // MARK: Fix

    @objc private func fixTapped() {
        guard !busy else { return }
        guard hasFullAccess else {
            return show("Turn on Allow Full Access: Settings > General > Keyboard > Keyboards > Fix Button")
        }
        let key = defaults.string(forKey: "key") ?? ""
        guard !key.isEmpty else {
            return show("Copy your Gemini key, then tap Paste key")
        }
        if textDocumentProxy.isSecureTextEntry == true {
            return show("Password boxes are never read")
        }

        let before = textDocumentProxy.documentContextBeforeInput ?? ""
        let after = textDocumentProxy.documentContextAfterInput ?? ""
        let original = before + after
        guard !original.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            return show("Nothing to fix. Type a message first")
        }

        setBusy(true)
        let words = defaults.string(forKey: "words") ?? ""
        let mode = selectedMode
        Task { [weak self] in
            do {
                let fixed = try await Gemini.fix(key: key, words: words, mode: mode, text: original)
                await MainActor.run { self?.replace(original: original, after: after, with: fixed) }
            } catch {
                await MainActor.run {
                    self?.setBusy(false)
                    self?.show((error as? GeminiError)?.message ?? "Could not fix text. Your text was kept.")
                }
            }
        }
    }

    private func replace(original: String, after: String, with fixed: String) {
        let nowText = (textDocumentProxy.documentContextBeforeInput ?? "")
            + (textDocumentProxy.documentContextAfterInput ?? "")
        guard nowText == original else {
            setBusy(false)
            return show("Text changed. Nothing was replaced")
        }
        if fixed == original.trimmingCharacters(in: .whitespacesAndNewlines) {
            setBusy(false)
            return show("Already looks good")
        }

        // Move the cursor to the end, then delete the old text and insert the new text.
        textDocumentProxy.adjustTextPosition(byCharacterOffset: after.count)
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.15) { [weak self] in
            guard let self = self else { return }
            for _ in 0..<original.count { self.textDocumentProxy.deleteBackward() }
            self.textDocumentProxy.insertText(fixed)
            self.setBusy(false)
            self.show("Done. Switch back with the globe key")
        }
    }

    private func setBusy(_ on: Bool) {
        busy = on
        fixButton.isEnabled = !on
        if on { spinner.startAnimating() } else { spinner.stopAnimating() }
    }

    private func show(_ message: String) {
        status.text = message
    }
}
