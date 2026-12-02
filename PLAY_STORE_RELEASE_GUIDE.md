# Google Play Store Publishing Guide — Ludu ভাই

> **Tagline**: "লুডু খেলি, খুশি থাকি" (*Play Ludo, Stay Happy!*)

This guide provides all the required metadata, store listing copy, graphics specifications, release bundle information, and policy declaration settings to publish **Ludu ভাই** on the Google Play Console.

---

## 1. Store Listing Metadata

### Application Name
`Ludu ভাই`

### Short Description (Max 80 Characters)
> `লুডু খেলি, খুশি থাকি! Classic Ludo with smart AI & 2-4 player pass & play.`

### Category & Tags
- **App Category**: Games -> Board
- **Tags**: `Ludo`, `Ludu`, `Ludu Bhai`, `Board Game`, `Offline Game`, `Pass and Play`, `Dice Game`, `Bangladesh`

---

## 2. Full Description (Play Store Copy)

```text
লুডু খেলি, খুশি থাকি! 🎉

Ludu ভাই (Ludu Bhai) হলো বাংলাদেশ ও ভারতের খেলোয়াড়দের জন্য তৈরি একটি সম্পূর্ণ দেশীয়, আকর্ষণীয় এবং রঙিন অফলাইন লুডু গেম! 

বন্ধুদের সাথে একই মোবাইলে পাস অ্যান্ড প্লে (Pass & Play) অফলাইনে খেলুন অথবা চ্যালেঞ্জিং AI কম্পিউটারের সাথে লড়াই করুন।

🌟 আকর্ষণীয় ফিচারসমূহ:

🎲 ঐতিহ্যবাহী ৪-কালার বোর্ড ও গোল্ডেন ক্রাউন:
ক্লাসিক লাল, সবুজ, হলুদ ও নীল বোর্ডের কেন্দ্রে রাজকীয় গোল্ডেন ক্রাউন ওয়াটারমার্ক সহ আকর্ষণীয় ডিজাইন।

💎 ৩ডি ডায়মন্ড / রত্ন গুটি (Gem Tokens):
চকচকে ৩ডি রুবি, এমারেল্ড, টোপাজ ও স্যাফায়ার ডায়মন্ড কাটিং গুটি।

👥 ২, ৩ ও ৪ প্লেয়ার মোড:
- ২ প্লেয়ার মোড: ঐতিহ্যবাহী লাল মিয়া (Player 1) vs নয়া মিয়া (Player 3) মুখোমুখি ডায়াগোনাল লড়াই!
- ডিফল্ট প্লেয়ার নাম: লাল মিয়া, সবুজ মেথলী, নয়া মিয়া এবং চান মিয়া (আপনি চাইলে নিজের নামও লিখতে পারবেন)।

🤖 স্মার্ট এআই কম্পিউটার (Vs Computer):
Easy, Medium এবং Hard লেভেলে কম্পিউটারের বিরুদ্ধে অফলাইনে খেলুন।

🎯 স্বয়ংক্রিয় চাল (Auto-Move) ও অটো-শিফট:
- একটিমাত্র চাল বাকি থাকলে গুটি স্বয়ংক্রিয়ভাবে সরে যাবে।
- চাল না থাকলে স্বয়ংক্রিয়ভাবে পরের প্লেয়ারের কাছে চাল চলে যাবে।

🎬 অনলাইন আনডু (Undo Move) ও রিওয়ার্ডেড অ্যাড:
ভুল চাল দিয়েছেন? রিওয়ার্ডেড ভিডিও অ্যাড দেখে শেষ চালটি আনডু করে আবার খেলার সুযোগ নিন! (ইন্টারনেট কানেকশন প্রয়োজন)।

🔊 আকর্ষক সাউন্ড ও ভাইব্রেশন ইফেক্টস:
রিয়েলিস্টিক ছক্কা রোল, গুটি চলাচল, কাটাকাটি ও বিজয়ী আতশবাজি সাউন্ড ইফেক্টস!

🌐 বাংলা ও ইংরেজি ভাষা সাপোর্টেড:
ইন-অ্যাপ ল্যাঙ্গুয়েজ সুইচার দিয়ে যখন খুশি বাংলা বা ইংরেজি ভাষা সিলেক্ট করুন।

ডিজিটাল বাংলাদেশে বন্ধু ও পরিবারের সবাইকে নিয়ে লুডু খেলার আনন্দ উপভোগ করুন!

ডেভেলপ করেছেন: bparvej (https://bparvej.ami.bd/)
© 2026 Ludu ভাই Team. All Rights Reserved.
```

---

## 3. Play Store Graphics & Screenshots Checklist

| Asset Type | Specifications | Status / File Path |
| :--- | :--- | :--- |
| **App Icon** | 512 x 512 px PNG (32-bit with alpha) | `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` |
| **Feature Graphic** | 1024 x 500 px PNG or JPEG | Required for store listing header |
| **Phone Screenshots** | Minimum 2 screenshots (16:9 or 19.5:9) | Available in `screenshots/` directory: |
| | - Home Screen | `screenshots/01_home_screen.png` |
| | - Player Selection | `screenshots/02_player_selection_screen.png` |
| | - Game Board Screen | `screenshots/03_game_board_screen.png` |
| | - Gem Tokens Preview | `screenshots/token_preview.png` |

---

## 4. App Release Artifacts & Signing Details

Upload the signed **Android App Bundle (.aab)** to the Production or Internal Testing track on Google Play Console:

- **Release AAB Path**: `app/build/outputs/bundle/release/app-release.aab`
- **Release APK Path**: `app/build/outputs/apk/release/app-release.apk`
- **Application ID**: `com.ludubhai.game`
- **Version Code**: `1`
- **Version Name**: `1.0.0`
- **Signing Keystore File**: `keystore/ludubhai_release.jks`
- **Keystore Credentials Config**: `keystore/keystore.properties`
- **Key Alias**: `ludubhai_key`
- **Store Password**: `ludubhaipassword`
- **Key Password**: `ludubhaipassword`

---

## 5. Google Play Console Declarations & Policy Settings

### A. App Content Declarations
1. **Privacy Policy**: `https://bparvej.ami.bd/`
2. **Ads Declaration**: Select **"Yes, my app contains ads"** (App uses Google Mobile Ads SDK for Banner, Interstitial, and Rewarded ads).
3. **App Access**: Select **"All functionality is available without restrictions"**.
4. **Target Audience & Content**:
   - Target age group: **13+ / Everyone**
   - Appeal to children: Select **No** (General audience).
5. **News App**: Select **No**.
6. **COVID-19 Contact Tracing / Status**: Select **No**.

### B. Data Safety Form Responses
- **Does your app collect or share user data?**: Select **Yes**.
- **Data Types Collected**:
  - **Device or Other IDs**: Collected by Google Mobile Ads SDK (AdMob) for advertising, analytics, and fraud prevention.
- **Data Handling**:
  - Data is encrypted in transit (HTTPS).
  - Users can request data deletion via developer URL.

---

## 6. Developer Contact & Marketing Details

- **Developer Name**: `bparvej`
- **Developer Website**: `https://bparvej.ami.bd/`
- **Support Email**: Developer email associated with your Google Play Console Account.
