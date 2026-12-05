const merchantIcons = { Groceries: "cart", Transport: "train", "Food and drink": "cup", Entertainment: "film", Home: "wrench" };
let card = null;
let revealed = false;

function renderCard() {
  const lastFour = card.number.slice(-4);
  document.getElementById("card-number").textContent = revealed ? card.number : `•••• •••• •••• ${lastFour}`;
  document.getElementById("card-expiry").textContent = revealed ? `${card.expiry}  CVC ${card.cvc}` : "Debit";
  document.getElementById("card-holder").textContent = card.holder;
  document.getElementById("reveal-card").innerHTML = `${DumbPay.icon("eye")}${revealed ? "Hide details" : "Show details"}`;
}

async function loadCard() {
  card = await DumbPay.api("/api/card");
  renderCard();
  const spent = card.activity.reduce((sum, item) => sum + item.amountCents, 0);
  document.getElementById("card-spent").textContent = DumbPay.money(spent);
  document.getElementById("card-count").textContent = card.activity.length;
  document.getElementById("card-activity").innerHTML = card.activity
    .map(
      (item) => `<div class="merchant-row"><span class="merchant-icon">${DumbPay.icon(merchantIcons[item.category] || "card")}</span>
      <div><strong>${DumbPay.escape(item.merchant)}</strong><span>${DumbPay.escape(item.category)} · ${DumbPay.timeAgo(item.createdAt)}</span></div>
      <b>− ${DumbPay.money(item.amountCents)}</b></div>`,
    )
    .join("");
}

document.getElementById("reveal-card").addEventListener("click", () => {
  revealed = !revealed;
  renderCard();
});

document.getElementById("freeze-card").addEventListener("click", (event) => {
  const frozen = event.currentTarget.classList.toggle("button-soft");
  event.currentTarget.innerHTML = `${DumbPay.icon("snow")}${frozen ? "Unfreeze card" : "Freeze card"}`;
  DumbPay.toast(frozen ? "Card frozen. New purchases will be declined." : "Card unfrozen.");
});

document.getElementById("topup-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const errorLine = document.getElementById("topup-error");
  errorLine.textContent = "";
  try {
    const amount = Number(document.getElementById("topup-amount").value.replace(/[$,\s]/g, ""));
    await DumbPay.api("/api/topups", { method: "POST", body: { amount } });
    await DumbPay.refreshBalance();
    DumbPay.toast(`Added ${DumbPay.money(Math.round(amount * 100))} to your balance`);
  } catch (failure) {
    errorLine.textContent = failure.message;
  }
});

DumbPay.loadShell("card").then(async () => {
  await DumbPay.refreshBalance();
  await loadCard();
});
