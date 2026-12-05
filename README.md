# 💸 DumbPay

**A payments app that is insecure on purpose.**

DumbPay looks like a polished, modern payments app: a social feed, pay and request, bill splitting, a debit card, an Android app and a full marketing site. Underneath, it makes the mistakes real payment apps make. It checks amounts only on the screen, lets two payments spend the same dollar, sends money from a link without asking, keeps the PIN in plain text and ships its payment keys in the code.

It is built by [Antihackers](https://antihackers.ai) as a safe target for security scanners, demos and learning.

> DumbPay is not a real payments app. No real money moves. Every person, balance, payment, card number, key and secret in this repo is made up, and none of the keys works anywhere.

## What it looks like

<table>
  <tr>
    <td width="50%"><img src="docs/screenshot-home.jpg" alt="The DumbPay homepage with a phone showing the payments feed"><br><b>Homepage.</b> Split the bill, keep the friends, lose the money.</td>
    <td width="50%"><img src="docs/screenshot-card.jpg" alt="The DumbPay Card section with three cards in 3D"><br><b>DumbPay Card.</b> Three finishes, one balance, no lock on it.</td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshot-wallet.jpg" alt="The signed-in wallet with a balance and the activity feed"><br><b>Wallet.</b> Maya's balance and everyone's tacos, pizza nights and rent.</td>
    <td width="50%"><img src="docs/screenshot-split.jpg" alt="Splitting a $248.60 dinner four ways"><br><b>Split a bill.</b> $62.15 each, as long as nobody asks the API directly.</td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshot-pay.jpg" alt="The pay screen refusing an amount of minus $500"><br><b>Pay or request.</b> The page refuses -$500. The server would have taken it.</td>
    <td width="50%"><img src="docs/screenshot-wallet-card.jpg" alt="The wallet's DumbPay Card page with Show details and Freeze card"><br><b>Card page.</b> In the Android app, "Show card details" puts the full number and CVC on a screen anyone can screenshot.</td>
  </tr>
</table>

## Why it exists

Security tools are easy to judge when you know what they should find. DumbPay gives you that: a realistic payments app, website and Android app with a published list of every planted problem.

- **If you run an app that moves money:** this is what "we lost money" usually looks like. Not a movie scene, just a check that lives only on the screen, a link that pays without asking or a key left in the app. See what a scan of DumbPay reports, then scan your own app.
- **If you build apps:** every issue here is a pattern worth recognizing in your own code. Each one is small and easy to read.
- **If you work in security:** use it as a known-answer target to test a scanner, a workflow or a new hire. [PLANTED.md](PLANTED.md) is the answer key.

The name is a nod to Nathan Fielder's Dumb Starbucks: put "Dumb" in front, and nobody mistakes it for the real thing.

## What's wrong with it

12 planted issues, all listed in [PLANTED.md](PLANTED.md). A few favorites:

| Try this | What happens |
|---|---|
| Send `-500` to a friend through `POST /api/transfers` | Your balance goes up by $500, pulled from your friend |
| As Theo, who has $88.20, send $88.20 to three friends at once | All three payments go through |
| Open `dumbpay://send?to=jordan-reyes&amount=25` on a phone with the app | The money is sent, with no confirmation and no PIN |
| Read the app's `dumbpay_prefs` preferences file | Your PIN, in plain text |
| Tap "Show card details" in the Android app and take a screenshot | The full card number and CVC, captured |
| Read `backend/src/main/resources/application.yml` or `PaymentsConfig.kt` | Payment secret keys that look live |

## Run it locally

You need a JDK 17. The backend serves the API and the website.

```
cd backend
./gradlew bootRun
```

Then open http://localhost:8082. Open http://localhost:8082/demo to go straight to the signed-in wallet, or sign in as `maya-chen` / `dumbpay`. Data lives in memory and resets on restart.

The Android app needs the Android SDK (compileSdk 36). Build it with `cd android && ./gradlew assembleDebug`; the emulator reaches the backend at `http://10.0.2.2:8082`.

**Public and scanner copies.** The two live money flaws, negative amounts and double spend, only run when `LIVE_FLAWS=true` or when the app is not on the `production` profile, so they are on when you run it locally. The public copy runs with `SPRING_PROFILES_ACTIVE=production` and no `LIVE_FLAWS`: it rejects amounts at or below $0 and runs transfers one at a time, and shows only the weaknesses in the code, config and Android app. The scanner copy adds `LIVE_FLAWS=true` and is reachable only from Antihackers scanner addresses. `/api/me` reports `liveFlaws`, so you can check which copy you're looking at.

## How it's built

| Path | What's there |
|---|---|
| `backend/` | Spring Boot 3.5 (Kotlin, Java 17) API, served on port 8082 |
| `backend/src/main/kotlin/com/dumbpay/` | Sessions, wallet, transfers (`TransferService.kt`), the payments client and the `LIVE_FLAWS` switch |
| `backend/src/main/resources/application.yml` | Server settings, and a payment secret key that shouldn't be there |
| `backend/src/main/resources/static/` | The website: marketing pages and the signed-in web wallet, in plain HTML, CSS and JavaScript |
| `backend/src/main/resources/static/images/photos/` | Generated photos used behind the phone mockups |
| `android/` | Kotlin and Jetpack Compose Android app that talks to the same API |
| `image-spec.json`, `IMAGE_PROMPTS.md` | The prompts for every generated photo on the site |
| `docs/` | The screenshots used in this README |
| `PLANTED.md` | Every planted issue and how to see it |

## Ground rules

- **Scan it, break it, learn from it.** That's what it's for. The live demo site is fair game for scanners and manual testing.
- **Don't reuse the weaknesses.** Nothing here is a pattern to copy into a real site.
- **Found a real problem?** If you find something that affects real people or systems, and not just the planted issues, tell us at [antihackers.ai](https://antihackers.ai).

## About Antihackers

[Antihackers](https://antihackers.ai) puts AI hackers to work on your side. They attack your websites, apps, APIs and code the way a real hacker would, find the weak spots first, and explain each one in plain words with how to fix it. DumbPay is one of a family of "Dumb" sample businesses we built to show what they find.

**Want to know what they would find on yours? [Point our AI hackers at your own site](https://antihackers.ai) before someone else does.**
