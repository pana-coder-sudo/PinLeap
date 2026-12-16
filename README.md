# PinLeap

**Open Google Maps links directly in Mudita Maps on your Mudita Kompakt.**

PinLeap is a lightweight companion utility designed specifically for the **Mudita Kompakt** (MuditaOS K 2.0). When you tap a shared Google Maps link in WhatsApp, SMS, or any other app, PinLeap extracts the coordinates in the background, opens **Mudita Maps**, enters the location into the search bar, and automatically selects the first result so the pin is placed on your map.

---

## Features
* **One-Tap Pinning:** Resolves short links (`maps.app.goo.gl`, `goo.gl`, `g.page`) and full Google Maps URLs automatically.
* **No Browser Needed:** Works without installing a full web browser on your Kompakt.
* **E-Ink Friendly Setup:** High-contrast black-and-white setup screen tailored for the Mudita Kompakt display.
* **Privacy First:** Runs 100% locally on your device. No analytics, no ads, no tracking, and no data collection.

---

## Installation & Setup

### 1. Install the APK
1. Download the latest `PinLeap_v1.0.apk` from the **[Releases](../../releases)** section.
2. Install it on your Mudita Kompakt via **Mudita Center** (or tap the `.apk` file directly in your file manager / WhatsApp on the device).

### 2. Enable Accessibility Service (One-Time Setup)
Because Mudita Maps currently does not process standard Android `geo:` intents automatically, PinLeap uses Android's Accessibility Service strictly within `com.mudita.maps` to enter the coordinates and select the first search result:

1. Open **PinLeap** on your Mudita Kompakt.
2. Tap **OPEN ACCESSIBILITY SETTINGS**.
3. Follow this path:
   `Settings > System > Accessibility > Downloaded apps > PinLeap > ON`
4. Confirm with **Allow / OK**.
5. Return to PinLeap — the status box should now display **`ACTIVE (READY TO USE)`**.

---

## Usage
Once enabled, simply tap any Google Maps link you receive (or use Android's **Share** menu and choose **PinLeap**). Mudita Maps will open and place the pin automatically.

> **Important Note (No Parallel Web Browser):**
> PinLeap is designed for a standard Mudita Kompakt setup **without** a sideloaded web browser. If you have a web browser (such as Chrome, Firefox, or Brave) installed on your Kompakt, that browser will intercept tapped links automatically and PinLeap will not trigger.

---

## Disclaimer
PinLeap is an independent, community-built utility and is **not affiliated with, endorsed by, or connected to Mudita or Google**. All product names, logos, and brands are property of their respective owners. Use this software at your own discretion.
