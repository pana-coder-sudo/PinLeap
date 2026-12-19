PinLeap

Open Google Maps links and standard Android geo: location intents directly in Mudita Maps on your Mudita Kompakt.
PinLeap is a lightweight, open-source companion utility designed specifically for the Mudita Kompakt (MuditaOS K 2.0). When you tap a shared Google Maps link in WhatsApp, SMS, or any other app—or tap an address in Contacts or Calendar (geo: intent)—PinLeap extracts the coordinates or location in the background, opens Mudita Maps, enters it into the search bar, and automatically selects the first result so the pin is placed on your map.

Features

• One-Tap Pinning: Resolves Google Maps short links (maps.app.goo.gl, goo.gl, g.page) and full Google Maps URLs automatically.
• Android geo: Intent Support (New in v1.1): Intercepts standard geo:lat,lon, geo:lat,lon?q=lat,lon(label), and geo:0,0?q=... intents from apps like Contacts, Calendar, and navigation tools.
• No Browser Needed: Works without installing a full web browser on your Kompakt.
• E-Ink Friendly Setup: High-contrast black-and-white setup screen tailored for the Mudita Kompakt display.
• Privacy First & Open Source: Runs 100% locally on your device. No analytics, no ads, no tracking, and no data collection.

Installation & Setup


1. Install the APK

• Download the latest PinLeap-v1.1.apk from the Releases section.
• Install it on your Mudita Kompakt via Mudita Center (or tap the .apk file directly in your file manager / WhatsApp on the device).

2. Enable Accessibility Service (One-Time Setup)

Because Mudita Maps currently does not process standard Android geo: intents automatically, PinLeap uses Android's Accessibility Service strictly within com.mudita.maps to enter the coordinates and select the first search result:
1. Open PinLeap on your Mudita Kompakt.
2. Tap OPEN ACCESSIBILITY SETTINGS.
3. Follow this path: Settings > System > Accessibility > Downloaded apps > PinLeap > ON
4. Confirm with Allow / OK.
5. Return to PinLeap — the status box should now display ACTIVE (READY TO USE).
(Note when updating: You can install v1.1 directly over v1.0. However, Android automatically turns off Accessibility Services after an app update for security reasons—simply toggle PinLeap back ON in Accessibility Settings after updating.)

Usage

Once enabled, simply tap any Google Maps link you receive (or tap an address/location in Contacts or Calendar). Mudita Maps will open and place the pin automatically.
Important Note (No Parallel Web Browser): PinLeap is designed for a standard Mudita Kompakt setup without a sideloaded web browser. If you have a web browser (such as Chrome, Firefox, or Brave) installed on your Kompakt, that browser will intercept tapped https:// links automatically and PinLeap will not trigger for web URLs (though standard geo: intents from Contacts/Calendar will still work).

Disclaimer

PinLeap is an independent, community-built utility and is not affiliated with, endorsed by, or connected to Mudita or Google. All product names, logos, and brands are property of their respective owners. Use this software at your own discretion.
PinLeap is an independent, community-built utility and is **not affiliated with, endorsed by, or connected to Mudita or Google**. All product names, logos, and brands are property of their respective owners. Use this software at your own discretion.
