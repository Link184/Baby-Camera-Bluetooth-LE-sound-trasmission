# BabyCamera redesign

HTML mockups of the new look. Open the inline styles for exact colours, sizes,
radii and spacing. `support.js` and the `{{ }}` / `<sc-if>` / `<sc-for>` markup
belong to the design tool; ignore them when implementing.

## Screens

| File | Implements |
| --- | --- |
| Main.dc.html | MonitorScreen before starting (role cards, pairing row, start button) |
| BabyListening.dc.html | MonitorScreen running as Baby |
| AddParent.dc.html | PairingQrDialog (as a full screen or bottom sheet) |
| ParentListening.dc.html | MonitorScreen running as Parent (ring gauge with threshold mark, slider) |
| ParentCrying.dc.html | Replaces CryingBanner with a full-screen alert |
| Scan.dc.html | ScanScreen |
| WatchListening.dc.html | Watch Monitor() (Wear OS + Apple Watch) |
| WatchCrying.dc.html | Watch Monitor() while crying |

Phone screens are 390x844 (dp), watch 320x320.

## Tokens

| Role | Colour |
| --- | --- |
| background | #110F2C (baby unit running: #0D0B24) |
| surface / card | #1B1842 |
| surface raised / selected | #231F55, #2D2866 |
| outline | #FFF1E0 at 10-22% alpha |
| onSurface | #FFF1E0 |
| onSurfaceVariant | #B8B2DA |
| primary (honey) / onPrimary | #FFD27A / #1E1A4A |
| secondary (connected) | #9D96FF |
| alert / onAlert | #FF8F87 / #2A0F25 |
| icon indigo | #5048C8 |

- Font: Nunito (400-900); JetBrains Mono 600 for unit codes like 7F3A-C21D.
- Shapes: cards 20-24dp, buttons are pills (56-64dp tall), touch targets >= 44dp.
- Motion: slow pulsing rings while listening (3.2s), fast while crying (1.6s);
  none when the system asks for reduced motion.
- Icons: simple 24dp stroke icons (1.8-2.2 stroke); no emoji.

## Copy to check

These lines are new in the design; keep them only if they are true:
- "Phone to phone over Bluetooth, end-to-end encrypted. No internet, no cloud."
- "Pairs once. After that the phones find each other by themselves."
- Level labels Calm / Stirring / Loud.

The design is dark only; the app currently follows the system light/dark setting.
