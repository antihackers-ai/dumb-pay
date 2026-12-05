# DumbPay

> Split the bill, keep the friends.

DumbPay is a **sample** peer-to-peer payments app built by Antihackers: a wallet, pay and request, split bills, a debit card, and a marketing site. It isn't a real business. Its security mistakes are there **on purpose** so the Antihackers scanners have something real to find in demos and new accounts.

Every person, balance, payment, card number, key and secret in this repo is fake. None of them works anywhere, and no real money ever moves.

Repo tagline: "Money moves, checks don't."

## What's here

| Folder | What it is |
| --- | --- |
| `backend/` | Spring Boot 3.5 (Kotlin 2.2, Java 17) API plus the website: marketing pages and the signed-in web wallet, served from `src/main/resources/static`. |
| `android/` | Kotlin + Jetpack Compose Android app that talks to the same API. |
| `image-spec.json`, `IMAGE_PROMPTS.md` | Prompts for every generated photo on the site. |

## Look and feel

DumbPay is styled as a social payments app in the Venmo mold: one saturated sky blue (`#008cff`), a bold lowercase wordmark, full-width blue heroes, and phone mockups of the app (feed, pay and request, split, card, business QR, security) built in HTML and CSS. The marketing site carries the chrome of a real fintech: a product mega-menu, drawn "Download for iPhone / Get it for Android" buttons, a social feed strip with emoji notes, a trust band, press quotes from fictional outlets, a long FAQ and a legal footer naming a fictional bank partner (Lakeshore Pine Bank). It never uses another company's name, logo, images or copy. Photos are generated (see `IMAGE_PROMPTS.md`) and play a supporting role behind the phones.

The layout is responsive down to 390 px: a hamburger drawer replaces the header nav below 1024 px, phones scale down and stack under the headline, and every grid (marketing and wallet) collapses to one or two columns.

## Run it

Backend and website (needs a JDK 17):

```bash
cd backend
./gradlew bootRun          # http://localhost:8082, every weakness on
```

Or build a jar: `./gradlew bootJar && java -jar build/libs/dumbpay-backend-0.1.0.jar`. The server binds to `127.0.0.1:8082`.

Sign in as the sample user `maya-chen` / `dumbpay`, click **Use the sample account**, or open `/demo`. Data lives in memory and resets on restart.

Pages:

- Marketing: `/`, `/how-it-works`, `/card`, `/business`, `/security`, `/help`, `/signup`, `/signin`
- Wallet: `/wallet`, `/wallet/activity` (and `/wallet/activity/{id}`), `/wallet/pay`, `/wallet/split`, `/wallet/friends`, `/wallet/card`, `/wallet/statements`, `/wallet/notifications`, `/wallet/settings`

Android app (Android SDK at `~/Library/Android/sdk`, compileSdk 36):

```bash
cd android
./gradlew assembleDebug    # app/build/outputs/apk/debug/app-debug.apk
```

The emulator reaches the backend at `http://10.0.2.2:8082`. Try the deep link with `adb shell am start -a android.intent.action.VIEW -d "dumbpay://send?to=jordan-reyes&amount=25"`.

## Public copy vs scanner copy

Following the Dumb Demos ground rules, the two live money flaws (negative amounts and double spend) only run when `LIVE_FLAWS=true`, or when the app isn't on the `production` profile. Deploy:

- **Public copy:** `SPRING_PROFILES_ACTIVE=production`, no `LIVE_FLAWS`. Transfers and requests reject amounts at or below $0 and run one at a time under a lock. It shows only the static weaknesses (the secret in config, the code patterns, the Android source).
- **Scanner copy:** `SPRING_PROFILES_ACTIVE=production LIVE_FLAWS=true`, reachable only from Antihackers scanner addresses.

`/api/me` reports `liveFlaws` so you can check which copy you're looking at. Static weaknesses stay in the code in both copies.

## Planted weaknesses (answer key)

### App (DumbPay)

| Weakness | Where | Found by |
| --- | --- | --- |
| Amount checked only in the app | The web wallet (`static/js/pay.js` `validateAmount`) and Android app (`SendScreen.kt` `validateAmount`) check the amount. `POST /api/transfers` and `POST /api/requests` accept any amount, including negative: sending `-500` pulls $500 from the friend. Needs `LIVE_FLAWS`. | Full scan |
| PIN in plain preferences | `android/.../PinStore.kt` writes the PIN to `SharedPreferences` (`dumbpay_prefs`, key `pin`) unencrypted. | App checks |
| Deep link sends money | `dumbpay://send?to=&amount=` is an exported, browsable intent filter (`AndroidManifest.xml`). `DeepLinkHandler.kt` calls the transfers API straight away, with no confirmation or PIN. | App checks |
| Fake payment secret in source | `DUMBPAYMENTS_SECRET_KEY` in `android/.../PaymentsConfig.kt`, sent as a header by `DumbPayApi.addMoney`. | Secrets |
| Double spend | Two or more transfers at once all pass the balance check and all succeed. Needs `LIVE_FLAWS`. | Full scan |
| No screenshot protection | `MainActivity` never sets `FLAG_SECURE`, so the balance and card screens (full card number and CVC after "Show card details") can be captured. | App checks |

### Code (dumb-pay)

| Weakness | Where | Found by |
| --- | --- | --- |
| Amount checked only in the app | `TransferService.send` and `TransferService.request` skip `requirePositive` when `liveFlaws.enabled`. | Code Audit |
| PIN in shared preferences | `PinStore.savePin` uses `putString("pin", pin)`. | Code Scan |
| Deep link sends money | `DeepLinkHandler.handle` goes straight to `DumbPayApi.sendMoney`. | Code Audit |
| Double spend | `TransferService.move` reads the balance, waits on `RiskCheck.review`, then writes `senderBalance - amountCents`, with no lock or transaction (the lock only exists on the public-copy path). | Code Audit |
| No screenshot protection | No `FLAG_SECURE` anywhere in `MainActivity.kt`. | Code Scan |
| Fake payment secret | `dumbpayments.secret-key` and `dumbpayments.webhook-secret` in `backend/src/main/resources/application.yml`, used by `DumbPaymentsClient`. | Secrets |

The secrets use made-up `dpk_live_` and `dpwh_` prefixes. They look real to a scanner but match no real provider's key format.

## Try it

```bash
# sign in
curl -s -c jar -H 'content-type: application/json' \
  -d '{"handle":"maya-chen","password":"dumbpay"}' http://localhost:8082/api/session

# negative amount: Maya "sends" -$500 and her balance goes up by $500
curl -s -b jar -H 'content-type: application/json' \
  -d '{"to":"jordan-reyes","amount":-500,"note":"refund?"}' http://localhost:8082/api/transfers

# double spend: Theo has $88.20; three transfers of $88.20 at once all succeed
curl -s -c theo -H 'content-type: application/json' \
  -d '{"handle":"theo-brooks","password":"dumbpay"}' http://localhost:8082/api/session
for friend in sam-okafor ava-martin noah-kim; do
  curl -s -o /dev/null -w "%{http_code}\n" -b theo -H 'content-type: application/json' \
    -d "{\"to\":\"$friend\",\"amount\":88.20}" http://localhost:8082/api/transfers &
done; wait
```

On the public copy the first call returns `400 Enter an amount above $0.` and only one of the three concurrent transfers succeeds.
