let activityFilter = "all";
let activity = [];

function renderActivity() {
  const query = document.getElementById("activity-search").value.trim().toLowerCase();
  const rows = activity.filter((transaction) => {
    if (activityFilter !== "all" && transaction.direction !== activityFilter) return false;
    const other = transaction.direction === "out" ? transaction.recipient : transaction.sender;
    return !query || other.name.toLowerCase().includes(query) || transaction.note.toLowerCase().includes(query);
  });
  let lastLabel = "";
  document.getElementById("activity-list").innerHTML =
    rows
      .map((transaction) => {
        const outgoing = transaction.direction === "out";
        const other = outgoing ? transaction.recipient : transaction.sender;
        const label = DumbPay.dayLabel(transaction.createdAt);
        const heading = label !== lastLabel ? `<div class="date-group">${label}</div>` : "";
        lastLabel = label;
        return `${heading}<a class="activity-row" href="/wallet/activity/${transaction.id}">
          ${DumbPay.avatar(other, 44)}
          <div><strong>${outgoing ? `You paid ${DumbPay.escape(other.name)}` : `${DumbPay.escape(other.name)} paid you`}</strong><span class="sub">${DumbPay.escape(transaction.note)}</span></div>
          <span class="feed-amount ${transaction.direction}">${outgoing ? "− " : "+ "}${DumbPay.money(transaction.amountCents)}</span>
          ${DumbPay.icon("arrowRight")}
        </a>`;
      })
      .join("") || '<p class="empty" style="padding:24px">No payments match.</p>';
}

document.querySelectorAll("#activity-tabs button").forEach((button) =>
  button.addEventListener("click", () => {
    activityFilter = button.dataset.filter;
    document.querySelectorAll("#activity-tabs button").forEach((other) => other.classList.toggle("active", other === button));
    renderActivity();
  }),
);
document.getElementById("activity-search").addEventListener("input", renderActivity);

DumbPay.loadShell("activity").then(async () => {
  activity = await DumbPay.api("/api/feed?scope=mine");
  const recent = activity.filter((transaction) => Date.now() - new Date(transaction.createdAt).getTime() < 30 * 86400000);
  document.getElementById("summary-in").textContent = DumbPay.money(recent.filter((item) => item.direction === "in").reduce((sum, item) => sum + item.amountCents, 0));
  document.getElementById("summary-out").textContent = DumbPay.money(recent.filter((item) => item.direction === "out").reduce((sum, item) => sum + item.amountCents, 0));
  document.getElementById("summary-count").textContent = recent.length;
  renderActivity();
});
