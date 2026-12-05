let friends = [];

function balanceChip(friend) {
  if (friend.owesYouCents > 0) return `<span class="chip chip-in">Owes you ${DumbPay.money(friend.owesYouCents)}</span>`;
  if (friend.youOweCents > 0) return `<span class="chip chip-out">You owe ${DumbPay.money(friend.youOweCents)}</span>`;
  return '<span class="chip chip-even">All square</span>';
}

function renderFriends() {
  const query = document.getElementById("friend-search").value.trim().toLowerCase();
  document.getElementById("friend-grid").innerHTML = friends
    .filter((friend) => !query || friend.person.name.toLowerCase().includes(query) || friend.person.handle.includes(query))
    .map(
      (friend) => `<article class="panel friend-card">
        <div class="friend-card-head">${DumbPay.avatar(friend.person, 56)}<div><strong>${DumbPay.escape(friend.person.name)}</strong><span>@${friend.person.handle}</span></div></div>
        <div>${balanceChip(friend)}</div>
        <p>${friend.paymentsTogether ? `<b>${friend.paymentsTogether} ${friend.paymentsTogether === 1 ? "payment" : "payments"} together.</b> Last: ${DumbPay.escape(friend.lastNote)}, ${DumbPay.timeAgo(friend.lastActivity)} ago.` : "No payments yet. Say hi with a coffee."}</p>
        <div class="row"><a class="button button-brand" href="/wallet/pay?to=${friend.person.handle}">Pay</a><a class="button button-ghost" href="/wallet/pay?mode=request&to=${friend.person.handle}">Request</a></div>
      </article>`,
    )
    .join("");
}

document.getElementById("friend-search").addEventListener("input", renderFriends);

DumbPay.loadShell("friends").then(async () => {
  friends = await DumbPay.api("/api/friends");
  renderFriends();
});
