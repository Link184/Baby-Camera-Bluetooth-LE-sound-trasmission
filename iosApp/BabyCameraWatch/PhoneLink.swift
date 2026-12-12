import Foundation
import MediaPlayer
import WatchConnectivity

/// The watch side of the link to the iPhone app (WatchBridge.swift there; keys and message types
/// must match). Runs while the app is on screen (wrist down included), and with the sound on also in
/// the background, as long as the sound has a background route (see `SoundPlayer`) and the iPhone
/// hasn't said it stopped listening. Tell it with `setOnScreen(_:)`. Main thread only.
final class PhoneLink: NSObject, ObservableObject, WCSessionDelegate {
    struct State {
        let listening: Bool
        let connected: Bool
        let status: String
        let crying: Bool
        let threshold: Float
    }

    /// The parent unit on the iPhone; nil until the iPhone has sent it once.
    @Published private(set) var state: State?

    /// Sound level from 0 to 1; nil when the iPhone hears nothing (not connected).
    @Published private(set) var level: Float?

    /// When the iPhone app last sent the level; nil before the first.
    @Published private(set) var lastHeard: Date?

    /// Whether the iPhone is in reach; nil until known.
    @Published private(set) var phoneReachable: Bool?

    /// Whether the watch plays the sound too; remembered.
    @Published private(set) var soundOn = UserDefaults.standard.bool(forKey: "sound")

    /// Runs while the link does.
    private var timer: Timer?
    private let player = SoundPlayer()

    /// The app is active, or frontmost with the wrist down; not in the background.
    private var onScreen = false

    override init() {
        super.init()
        player.onStarted = { [weak self] in self?.update() }
        // Now Playing (shown on the watch while the sound plays in the background): pause stops it.
        let commands = MPRemoteCommandCenter.shared()
        for command in [commands.pauseCommand, commands.stopCommand, commands.togglePlayPauseCommand] {
            command.addTarget { [weak self] _ in
                DispatchQueue.main.async { self?.setSound(false) }
                return .success
            }
        }
        commands.playCommand.isEnabled = false
        if WCSession.isSupported() {
            WCSession.default.delegate = self
            WCSession.default.activate()
        }
    }

    /// Call with every scene phase change: true unless the phase is `.background`.
    func setOnScreen(_ onScreen: Bool) {
        self.onScreen = onScreen
        update()
    }

    func toggleSound() {
        setSound(!soundOn)
    }

    func dismiss() {
        send("dismiss")
    }

    private func setSound(_ on: Bool) {
        guard on != soundOn else { return }
        soundOn = on
        UserDefaults.standard.set(soundOn, forKey: "sound")
        update()
        if timer != nil { send("watching") }
    }

    /// Whether to go on behind the watch face.
    private var playsInBackground: Bool {
        soundOn && player.playsInBackground && state?.listening != false
    }

    /// Starts and stops the link and the player for the current state.
    private func update() {
        let run = onScreen || playsInBackground
        if run && timer == nil {
            send("watching")
            // The iPhone sends the level for 25 s after each "watching".
            timer = Timer.scheduledTimer(withTimeInterval: 10, repeats: true) { [weak self] _ in
                self?.send("watching")
            }
        } else if !run && timer != nil {
            timer?.invalidate()
            timer = nil
            send("stopped")
        }
        if timer != nil && soundOn { player.start() } else { player.stop() }
        var nowPlaying: [String: Any]?
        if timer != nil && player.playsInBackground {
            nowPlaying = [MPMediaItemPropertyTitle: "Baby's sound", MPNowPlayingInfoPropertyIsLiveStream: true]
        }
        MPNowPlayingInfoCenter.default().nowPlayingInfo = nowPlaying
    }

    private func send(_ type: String) {
        let session = WCSession.default
        guard session.activationState == .activated, session.isReachable else { return }
        session.sendMessage(["type": type, "sound": soundOn], replyHandler: nil, errorHandler: nil)
    }

    private func apply(_ context: [String: Any]) {
        guard let status = context["status"] as? String else { return }
        state = State(
            listening: context["listening"] as? Bool ?? false,
            connected: context["connected"] as? Bool ?? false,
            status: status,
            crying: context["crying"] as? Bool ?? false,
            threshold: (context["threshold"] as? NSNumber)?.floatValue ?? 0.5
        )
        update()
    }

    // MARK: - WCSessionDelegate (called on a background queue)

    func session(_ session: WCSession, activationDidCompleteWith activationState: WCSessionActivationState, error: Error?) {
        let context = session.receivedApplicationContext
        let reachable = session.isReachable
        DispatchQueue.main.async {
            self.apply(context)
            self.phoneReachable = reachable
            if self.timer != nil { self.send("watching") } // started before activation
        }
    }

    func session(_ session: WCSession, didReceiveApplicationContext applicationContext: [String: Any]) {
        DispatchQueue.main.async { self.apply(applicationContext) }
    }

    func session(_ session: WCSession, didReceiveMessage message: [String: Any]) {
        guard let level = (message["level"] as? NSNumber)?.floatValue else { return }
        let sound = (message["sound"] as? Data).map(AdpcmPacket.split) ?? []
        DispatchQueue.main.async {
            self.level = level < 0 ? nil : level
            self.lastHeard = Date()
            if self.soundOn && self.timer != nil { sound.forEach(self.player.play) }
        }
    }

    func sessionReachabilityDidChange(_ session: WCSession) {
        let reachable = session.isReachable
        DispatchQueue.main.async {
            self.phoneReachable = reachable
            if reachable && self.timer != nil { self.send("watching") }
        }
    }
}
