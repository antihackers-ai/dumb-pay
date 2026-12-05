const kindIcons = { payment: "send", request: "split", card: "card", security: "shield", product: "bolt" };

function renderNotifications(notifications) {
  let lastLabel = "";
  document.getElementById("notification-list").innerHTML = notifications
    .map((notification) => {
      const label = DumbPay.dayLabel(notification.createdAt);
      const heading = label !== lastLabel ? `<div class="date-group">${label}</div>` : "";
      lastLabel = label;
      const visual = notification.person ? DumbPay.avatar(notification.person, 44) : `<span class="kind-icon ${notification.kind}">${DumbPay.icon(kindIcons[notification.kind])}</span>`;
      return `${heading}<a class="notification-row ${notification.unread ? "unread" : ""}" href="${notification.link}">${visual}<div><strong>${DumbPay.escape(notification.title)}</strong><p>${DumbPay.escape(notification.body)}</p></div><time>${DumbPay.timeAgo(notification.createdAt)}</time></a>`;
    })
    .join("");
}

DumbPay.loadShell("notifications").then(async () => {
  const notifications = await DumbPay.api("/api/notifications");
  renderNotifications(notifications);
  document.getElementById("mark-read").addEventListener("click", () => {
    renderNotifications(notifications.map((notification) => ({ ...notification, unread: false })));
    document.querySelectorAll("[data-notification-count]").forEach((element) => (element.hidden = true));
  });
});
