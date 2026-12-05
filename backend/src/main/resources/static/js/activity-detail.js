const transactionId = window.location.pathname.split("/").pop();

function renderDetail(detail, me) {
  const transaction = detail.transaction;
  const isMine = transaction.amountCents !== null;
  const outgoing = transaction.direction === "out";
  const amount = isMine
    ? `<div class="detail-amount ${transaction.direction}">${outgoing ? "−" : "+"}${DumbPay.money(transaction.amountCents)}</div>`
    : '<div class="detail-amount" style="font-size:22px;letter-spacing:0;color:var(--muted);font-weight:600">Amount is private</div>';
  const visibility = { public: "Everyone", friends: "Friends", private: "Only the two of you" }[transaction.visibility];
  const other = outgoing ? transaction.recipient : transaction.sender;
  document.getElementById("detail").innerHTML = `
    <div class="detail-head">
      <div class="detail-parties">${DumbPay.avatar(transaction.sender, 64)}${DumbPay.icon("arrowRight")}${DumbPay.avatar(transaction.recipient, 64)}</div>
      <p class="detail-title"><b>${DumbPay.escape(transaction.sender.name)}</b> paid <b>${DumbPay.escape(transaction.recipient.name)}</b></p>
      ${amount}
      <p class="detail-note">${DumbPay.escape(transaction.note)}</p>
      <span class="status-pill">${DumbPay.icon("check")}${detail.status}</span>
    </div>
    <div class="detail-meta">
      <div><span>Date</span><strong>${new Date(transaction.createdAt).toLocaleString("en-US", { dateStyle: "medium", timeStyle: "short" })}</strong></div>
      <div><span>Reference</span><strong>${detail.reference}</strong></div>
      <div><span>Paid with</span><strong>${isMine ? detail.fundingSource : "Hidden"}</strong></div>
      <div><span>Who can see it</span><strong>${visibility}</strong></div>
    </div>
    ${
      isMine
        ? `<div class="detail-actions">
            <a class="button button-brand button-small" href="/wallet/pay?to=${other.handle}">Pay ${DumbPay.escape(other.name.split(" ")[0])} again</a>
            <a class="button button-ghost button-small" href="/wallet/pay?mode=request&to=${other.handle}">Request</a>
            <a class="button button-ghost button-small" href="/wallet/split">Split this</a>
            <a class="button button-ghost button-small" href="/help" style="margin-left:auto">Report a problem</a>
          </div>`
        : ""
    }
    <div class="comments">
      <div class="panel-title"><h3>${transaction.likes} likes · ${detail.comments.length} comments</h3><button class="button button-soft button-small" id="like-button">${DumbPay.icon("heart")}Like</button></div>
      ${detail.comments
        .map((comment) => `<div class="comment">${DumbPay.avatar(comment.author, 36)}<div><strong>${DumbPay.escape(comment.author.name)}</strong><span>${DumbPay.timeAgo(comment.createdAt)}</span><p>${DumbPay.escape(comment.text)}</p></div></div>`)
        .join("")}
      <form class="comment-form" id="comment-form">${DumbPay.avatar(me, 36)}<input class="input" id="comment-text" placeholder="Add a comment" maxlength="280"><button class="button button-ink button-small" type="submit">Post</button></form>
    </div>`;
  document.getElementById("like-button").addEventListener("click", async () => {
    await DumbPay.api(`/api/transfers/${transactionId}/like`, { method: "POST" });
    load(me);
  });
  document.getElementById("comment-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const text = document.getElementById("comment-text").value.trim();
    if (!text) return;
    const updated = await DumbPay.api(`/api/transfers/${transactionId}/comments`, { method: "POST", body: { text } });
    renderDetail(updated, me);
  });
}

async function load(me) {
  try {
    renderDetail(await DumbPay.api(`/api/transfers/${transactionId}`), me);
  } catch (failure) {
    document.getElementById("detail").innerHTML = `<div class="detail-head"><h2>Payment not found</h2><p class="muted" style="margin-top:8px">${DumbPay.escape(failure.message)}</p></div>`;
  }
}

DumbPay.loadShell("activity").then(({ me }) => load(me));
