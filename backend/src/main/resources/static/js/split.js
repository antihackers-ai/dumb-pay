const selected = new Set(["jordan-reyes", "priya-patel", "sam-okafor"]);
let includeMe = true;
let people = [];
let me = null;

const totalInput = document.getElementById("split-total");
const noteInput = document.getElementById("split-note");

function totalCents() {
  const value = Number(totalInput.value.replace(/[$,\s]/g, ""));
  return Number.isFinite(value) ? Math.round(value * 100) : 0;
}

function renderPeople() {
  document.getElementById("split-people").innerHTML = people
    .map(
      (person) => `<button type="button" class="split-person ${selected.has(person.handle) ? "selected" : ""}" data-handle="${person.handle}">
        ${DumbPay.avatar(person, 40)}<div><strong>${DumbPay.escape(person.name)}</strong><span>@${person.handle}</span></div>
        <span class="check">${DumbPay.icon("check")}</span></button>`,
    )
    .join("");
  document.querySelectorAll("#split-people [data-handle]").forEach((button) =>
    button.addEventListener("click", () => {
      const handle = button.dataset.handle;
      selected.has(handle) ? selected.delete(handle) : selected.add(handle);
      renderPeople();
      renderReceipt();
    }),
  );
}

function renderReceipt() {
  const total = totalCents();
  const headcount = selected.size + (includeMe ? 1 : 0);
  const share = headcount ? Math.round(total / headcount) : 0;
  document.getElementById("receipt-total").textContent = DumbPay.money(total);
  document.getElementById("receipt-sub").textContent = headcount ? `Split ${headcount} ways · ${DumbPay.money(share)} each` : "Pick who you're splitting with";
  const lines = people.filter((person) => selected.has(person.handle)).map((person) => `<div class="receipt-line">${DumbPay.avatar(person, 30)}<span>${DumbPay.escape(person.name)}</span><b>${DumbPay.money(share)}</b></div>`);
  if (includeMe && me) lines.unshift(`<div class="receipt-line">${DumbPay.avatar(me, 30)}<span>You</span><b>${DumbPay.money(share)}</b></div>`);
  document.getElementById("receipt-lines").innerHTML = lines.join("");
  document.getElementById("split-submit").textContent = selected.size ? `Send ${selected.size} request${selected.size === 1 ? "" : "s"}` : "Send requests";
}

document.getElementById("include-me").addEventListener("click", (event) => {
  includeMe = !includeMe;
  event.currentTarget.classList.toggle("off", !includeMe);
  renderReceipt();
});
totalInput.addEventListener("input", renderReceipt);

document.getElementById("split-submit").addEventListener("click", async (event) => {
  const errorLine = document.getElementById("split-error");
  errorLine.textContent = "";
  if (totalCents() <= 0) return (errorLine.textContent = "Enter the bill total.");
  if (!selected.size) return (errorLine.textContent = "Pick at least one friend.");
  event.currentTarget.disabled = true;
  try {
    const result = await DumbPay.api("/api/splits", {
      method: "POST",
      body: { total: totalCents() / 100, note: noteInput.value.trim() || "Split", friends: [...selected], includeMe },
    });
    DumbPay.toast(`Sent ${result.requests.length} requests for ${DumbPay.money(result.shareCents)} each`);
  } catch (failure) {
    errorLine.textContent = failure.message;
  } finally {
    event.currentTarget.disabled = false;
  }
});

DumbPay.loadShell("split").then(async (shell) => {
  me = shell.me;
  people = await DumbPay.api("/api/people");
  renderPeople();
  renderReceipt();
});
