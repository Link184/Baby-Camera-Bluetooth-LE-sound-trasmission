<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png" width="128" alt="BabyCamera app icon">
</p>

<h1 align="center">BabyCamera</h1>

<p align="center">
  <strong>The baby monitor that's already in your drawer.</strong><br>
  Turn a spare phone into a private baby monitor. No Wi-Fi, no cloud, no account.
</p>

<p align="center">
  Android · iPhone · Wear OS · Apple Watch
</p>

<p align="center">
  <img src="docs/screenshots/baby.png" width="260" alt="The baby phone, ready to listen">
  &nbsp;&nbsp;
  <img src="docs/screenshots/parent.png" width="260" alt="The parent phone, paired with a baby unit">
</p>

Leave one phone by the crib. Take yours to the kitchen, the garden or the sofa.
You'll hear every sigh, babble and cry, sent straight from one phone to the other
over Bluetooth, and nowhere else.

## Why you'll like it

- **Private.** The sound goes phone to phone, end-to-end encrypted. No servers, no sign-up, no cloud.
- **Works anywhere.** No Wi-Fi or internet needed: at home, at grandma's, on holiday.
- **Alerts that make sense.** You choose how loud is too loud. A slammed door won't set it off; real crying will.
- **Speaks up when the link drops.** If the baby phone goes out of range or switches off, your phone sounds an alarm. When it's back, they reconnect by themselves.
- **For the whole family.** Up to four phones can listen to the same baby.
- **On your wrist.** The watch app shows the sound level, tells you when the baby cries and can play the sound too.
- **Runs in the background.** Screen off or another app open, it keeps listening. When nobody is listening, the baby phone turns its microphone off to save battery.

## How it works

1. **On the baby phone**, choose *Baby* and tap *Add a parent unit*. A QR code appears.
2. **On your phone**, choose *Parent* and scan the code. You only pair once.
3. **Start both.** Sweet dreams.

## Sound only, on purpose

Despite the name, BabyCamera doesn't stream video. Sound is all you need to know
your little one is awake, and it fits easily over Bluetooth, with no network
in between. The camera is used once: to scan the pairing code.

## Who can listen

Only the phones you pair. Each one gets its own key through the QR code, and a code
works for one phone only, within 10 minutes. The baby phone lists every paired phone,
and removing one cuts it off at once.

## What you need

- Two phones with Android 10+ or iOS 16+. Mix and match.
- Optional: a Wear OS 3+ watch or an Apple Watch (watchOS 10+) paired with your phone.

> **Tip:** try it once before bedtime. Start both phones, walk to where you'll spend
> the evening and check that you can hear. Walls and floors shorten Bluetooth range.

## Build it yourself

- **Android and Wear OS:** open the project in Android Studio and run `app` (phone) or `wear` (watch).
- **iPhone and Apple Watch:** open `iosApp/iosApp.xcodeproj` in Xcode, choose your signing team and run `iosApp`. The watch app comes with it.

Made with Kotlin Multiplatform and Compose Multiplatform: one codebase for Android and iPhone.

## Contributing

Found a bug or have an idea? Open an issue or send a pull request. Both are welcome.

## License

[MIT](LICENSE). Use it, change it, share it.

---

<sub>BabyCamera is an extra pair of ears, not a medical device. It doesn't replace checking on your baby.</sub>
