DumbPay.loadShell("statements").then(async () => {
  const statements = await DumbPay.api("/api/statements");
  const latest = statements[0];
  document.getElementById("statement-hero").innerHTML = `
    <div style="display:flex;justify-content:space-between;align-items:center">
      <div><h2>${latest.label}</h2><p class="muted" style="font-size:14px">Month to date · ${latest.transactionCount} payments</p></div>
      <a class="button button-ink button-small" href="/api/statements/${latest.month}.csv">${DumbPay.icon("arrowRight")}Download CSV</a>
    </div>
    <div class="statement-figures">
      <div><span>Opening balance</span><strong>${DumbPay.money(latest.openingCents)}</strong></div>
      <div><span>Received</span><strong style="color:var(--positive)">+${DumbPay.money(latest.receivedCents)}</strong></div>
      <div><span>Sent</span><strong>−${DumbPay.money(latest.sentCents)}</strong></div>
      <div><span>Card spending</span><strong>−${DumbPay.money(latest.cardCents)}</strong></div>
      <div><span>Closing balance</span><strong>${DumbPay.money(latest.closingCents)}</strong></div>
    </div>`;
  document.getElementById("statement-rows").innerHTML = statements
    .map(
      (statement) => `<tr><td>${statement.label}</td><td>${statement.transactionCount}</td><td>+${DumbPay.money(statement.receivedCents)}</td><td>−${DumbPay.money(statement.sentCents)}</td><td>${DumbPay.money(statement.closingCents)}</td><td><a href="/api/statements/${statement.month}.csv">CSV</a></td></tr>`,
    )
    .join("");
});
