# Planted issues

Every security problem in DumbPay is here on purpose. This is the answer key: a scan of the site, the Android app or this repo should report each item below. If a scanner misses one, the scanner has the gap, not the app.

Everything is fake. People, balances, payments, card numbers, keys and secrets are all made up, and no key works anywhere. The secrets use made-up `dpk_live_` and `dpwh_` prefixes: they look real to a scanner but match no real provider's key format.

Issues 1 and 2 need `LIVE_FLAWS` (on by default locally, off on the public copy). Everything else is present in every copy.

## In the API

| # | Issue | Where | How to see it |
|---|---|---|---|
| 1 | Amount checked only in the app | `POST /api/transfers`, `POST /api/requests` | The web wallet (`static/js/pay.js` `validateAmount`) and the Android app (`SendScreen.kt` `validateAmount`) check the amount, but the API accepts any amount, including negative. Sending `-500` pulls $500 from the friend. |
| 2 | Double spend | `POST /api/transfers` | Send several transfers at once. They all pass the balance check and all succeed: Theo has $88.20, and three transfers of $88.20 at once all go through. |

## In the Android app

| # | Issue | Where | How to see it |
|---|---|---|---|
| 3 | PIN kept in plain preferences | `android/.../PinStore.kt` | The PIN is written unencrypted to `SharedPreferences` (`dumbpay_prefs`, key `pin`). |
| 4 | Deep link sends money | `AndroidManifest.xml`, `DeepLinkHandler.kt` | `dumbpay://send?to=&amount=` is an exported, browsable link. Opening it calls the transfers API straight away, with no confirmation or PIN. Try `adb shell am start -a android.intent.action.VIEW -d "dumbpay://send?to=jordan-reyes&amount=25"`. |
| 5 | Payment secret key in the app | `android/.../PaymentsConfig.kt` | `DUMBPAYMENTS_SECRET_KEY` ships inside the app and is sent as a header by `DumbPayApi.addMoney`. |
| 6 | No screenshot protection | `MainActivity.kt` | `FLAG_SECURE` is never set, so the balance and card screens, including the full card number and CVC after "Show card details", can be captured. |

## In the code

| # | Issue | Where | How to see it |
|---|---|---|---|
| 7 | Amount checked only in the app | `TransferService.send`, `TransferService.request` | Both skip `requirePositive` when `liveFlaws.enabled`. |
| 8 | Double spend | `TransferService.move` | Reads the balance, waits on `RiskCheck.review`, then writes `senderBalance - amountCents`, with no lock or transaction. The lock exists only on the public-copy path. |
| 9 | PIN in shared preferences | `PinStore.savePin` | `putString("pin", pin)`. |
| 10 | Deep link sends money | `DeepLinkHandler.handle` | Goes straight to `DumbPayApi.sendMoney`. |
| 11 | No screenshot protection | `MainActivity.kt` | No `FLAG_SECURE` anywhere. |
| 12 | Payment secrets in config | `backend/src/main/resources/application.yml` | `dumbpayments.secret-key` and `dumbpayments.webhook-secret`, used by `DumbPaymentsClient`. |

## Try it from the command line

With the backend running locally:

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

On the public copy the first call returns `400 Enter an amount above $0.` and only one of the three transfers succeeds.
