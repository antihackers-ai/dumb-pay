let feedScope = "everyone";

function feedItem(transaction) {
  const isMine = transaction.amountCents !== null;
  const amount = isMine
    ? `<span class="feed-amount ${transaction.direction}">${transaction.direction === "in" ? "+ " : "− "}${DumbPay.money(transaction.amountCents)}</span>`
    : "<span></span>";
  const visibilityIcon = { public: "globe", friends: "friends", private: "lock" }[transaction.visibility];
  return `<article class="feed-item">
    ${DumbPay.avatar(transaction.sender, 48)}
    <div>
      <div class="feed-line"><b>${DumbPay.escape(transaction.sender.name)}</b> paid <b>${DumbPay.escape(transaction.recipient.name)}</b></div>
      <div class="feed-meta">${DumbPay.timeAgo(transaction.createdAt)} · ${DumbPay.icon(visibilityIcon)}</div>
      <p class="feed-note">${DumbPay.escape(transaction.note)}</p>
      <div class="feed-social">
        <button data-like="${transaction.id}" class="${transaction.likes > 0 ? "" : ""}">${DumbPay.icon("heart")}${transaction.likes || ""}</button>
        <button>${DumbPay.icon("comment")}${transaction.comments || ""}</button>
      </div>
    </div>
    ${amount}
  </article>`;
}

async function loadFeed() {
  const feed = await DumbPay.api(`/api/feed?scope=${feedScope}`);
  const container = document.getElementById("feed");
  container.innerHTML = feed.map(feedItem).join("");
  container.querySelectorAll("[data-like]").forEach((button) =>
    button.addEventListener("click", async () => {
      const updated = await DumbPay.api(`/api/transfers/${button.dataset.like}/like`, { method: "POST" });
      button.classList.add("liked");
      button.innerHTML = `${DumbPay.icon("heart")}${updated.likes}`;
    }),
  );
}

async function loadRequests() {
  const requests = await DumbPay.api("/api/requests");
  DumbPay.renderRequests(document.getElementById("incoming-requests"), requests.incoming, "incoming", refresh);
}

async function loadFriends() {
  const people = await DumbPay.api("/api/people");
  document.getElementById("friends").innerHTML = people
    .slice(0, 8)
    .map((person) => `<a class="friend" href="/wallet/pay?to=${person.handle}">${DumbPay.avatar(person, 52)}<span>${DumbPay.escape(person.name.split(" ")[0])}</span></a>`)
    .join("");
}

async function refresh() {
  await Promise.all([loadFeed(), loadRequests(), DumbPay.refreshBalance()]);
}

document.querySelectorAll("#feed-tabs button").forEach((button) =>
  button.addEventListener("click", () => {
    feedScope = button.dataset.scope;
    document.querySelectorAll("#feed-tabs button").forEach((other) => other.classList.toggle("active", other === button));
    loadFeed();
  }),
);

DumbPay.loadShell("home").then(() => Promise.all([loadFeed(), loadRequests(), loadFriends()]));
