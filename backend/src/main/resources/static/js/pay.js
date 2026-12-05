const parameters = new URLSearchParams(window.location.search);
let mode = parameters.get("mode") === "request" ? "request" : "pay";
let recipient = null;
let people = [];
let balanceCents = 0;

const amountInput = document.getElementById("amount");
const submitButton = document.getElementById("pay-submit");
const errorLine = document.getElementById("pay-error");

function renderMode() {
  document.querySelectorAll("#mode-toggle button").forEach((button) => button.classList.toggle("active", button.dataset.mode === mode));
  submitButton.textContent = mode === "pay" ? "Pay" : "Request";
  document.getElementById("recipient-label").textContent = mode === "pay" ? "To" : "From";
  document.getElementById("amount-hint").textContent = mode === "pay" ? `${DumbPay.money(balanceCents)} available` : "They'll get a request to pay you";
}

function renderPeople(query) {
  const search = query.trim().toLowerCase().replace(/^@/, "");
  const matches = people.filter((person) => !search || person.name.toLowerCase().includes(search) || person.handle.includes(search)).slice(0, 6);
  document.getElementById("people-results").innerHTML = matches
    .map((person) => `<button type="button" class="person-option" data-handle="${person.handle}">${DumbPay.avatar(person, 40)}<div><strong>${DumbPay.escape(person.name)}</strong><span>@${person.handle}</span></div></button>`)
    .join("");
  document.querySelectorAll("#people-results [data-handle]").forEach((button) => button.addEventListener("click", () => pickRecipient(button.dataset.handle)));
}

function pickRecipient(handle) {
  recipient = people.find((person) => person.handle === handle) || null;
  const picked = document.getElementById("recipient-picked");
  picked.hidden = !recipient;
  document.getElementById("recipient-picker").hidden = Boolean(recipient);
  if (recipient) {
    picked.innerHTML = `<div class="recipient-picked">${DumbPay.avatar(recipient, 44)}<div><strong>${DumbPay.escape(recipient.name)}</strong><span>@${recipient.handle}</span></div><button type="button" id="change-recipient">Change</button></div>`;
    document.getElementById("change-recipient").addEventListener("click", () => pickRecipient(null));
  }
}

// Amount rules live here in the browser; the transfers API takes whatever it is sent.
function validateAmount(amount) {
  if (!Number.isFinite(amount) || amount <= 0) return "Enter an amount above $0.";
  if (amount > 5000) return "You can send up to $5,000 at a time.";
  if (mode === "pay" && Math.round(amount * 100) > balanceCents) return "That's more than your DumbPay balance.";
  return null;
}

async function loadRequests() {
  const requests = await DumbPay.api("/api/requests");
  DumbPay.renderRequests(document.getElementById("incoming-requests"), requests.incoming, "incoming", refresh);
  DumbPay.renderRequests(document.getElementById("outgoing-requests"), requests.outgoing, "outgoing", refresh);
}

async function refresh() {
  const me = await DumbPay.refreshBalance();
  balanceCents = me.balanceCents;
  renderMode();
  await loadRequests();
}

document.querySelectorAll("#mode-toggle button").forEach((button) =>
  button.addEventListener("click", () => {
    mode = button.dataset.mode;
    renderMode();
  }),
);
document.getElementById("recipient-search").addEventListener("input", (event) => renderPeople(event.target.value));

document.getElementById("pay-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  errorLine.textContent = "";
  const amount = Number(amountInput.value.replace(/[$,\s]/g, ""));
  if (!recipient) return (errorLine.textContent = "Choose who this is for.");
  const problem = validateAmount(amount);
  if (problem) return (errorLine.textContent = problem);
  const note = document.getElementById("note").value.trim();
  submitButton.disabled = true;
  try {
    if (mode === "pay") {
      await DumbPay.api("/api/transfers", { method: "POST", body: { to: recipient.handle, amount, note, visibility: document.getElementById("visibility").value } });
      DumbPay.toast(`You paid ${recipient.name.split(" ")[0]} ${DumbPay.money(Math.round(amount * 100))}`);
    } else {
      await DumbPay.api("/api/requests", { method: "POST", body: { from: recipient.handle, amount, note } });
      DumbPay.toast(`Requested ${DumbPay.money(Math.round(amount * 100))} from ${recipient.name.split(" ")[0]}`);
    }
    amountInput.value = "";
    document.getElementById("note").value = "";
    await refresh();
  } catch (failure) {
    errorLine.textContent = failure.message;
  } finally {
    submitButton.disabled = false;
  }
});

DumbPay.loadShell("pay").then(async ({ me }) => {
  balanceCents = me.balanceCents;
  people = await DumbPay.api("/api/people");
  renderPeople("");
  if (parameters.get("to")) pickRecipient(parameters.get("to"));
  if (parameters.get("amount")) amountInput.value = parameters.get("amount");
  renderMode();
  await loadRequests();
});
