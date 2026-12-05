const icons = {
  home: '<path d="M3 10.5 12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6h-6v6H4a1 1 0 0 1-1-1z"/>',
  send: '<path d="M21 3 10 14"/><path d="M21 3l-7 18-4-7-7-4z"/>',
  split: '<path d="M12 3v18"/><path d="M5 7h4"/><path d="M5 12h4"/><path d="M15 7h4"/><path d="M15 12h4"/><rect x="2" y="3" width="20" height="18" rx="3"/>',
  card: '<rect x="2" y="5" width="20" height="14" rx="3"/><path d="M2 10h20"/><path d="M6 15h4"/>',
  activity: '<path d="M3 12h4l3-8 4 16 3-8h4"/>',
  settings: '<circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.7 1.7 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.8-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.8l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.8.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.8V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1z"/>',
  heart: '<path d="M20.8 4.6a5.5 5.5 0 0 0-7.8 0L12 5.7l-1-1.1a5.5 5.5 0 0 0-7.8 7.8l1 1.1L12 21l7.8-7.5 1-1.1a5.5 5.5 0 0 0 0-7.8z"/>',
  comment: '<path d="M21 12a8 8 0 0 1-11.6 7.1L3 21l1.9-5.6A8 8 0 1 1 21 12z"/>',
  globe: '<circle cx="12" cy="12" r="9"/><path d="M3 12h18"/><path d="M12 3a14 14 0 0 1 0 18a14 14 0 0 1 0-18z"/>',
  friends: '<circle cx="9" cy="8" r="3.5"/><path d="M2.5 20a6.5 6.5 0 0 1 13 0"/><path d="M16 4.6a3.5 3.5 0 0 1 0 6.8"/><path d="M18 14.2a6.5 6.5 0 0 1 3.5 5.8"/>',
  lock: '<rect x="4" y="11" width="16" height="10" rx="2"/><path d="M8 11V7a4 4 0 0 1 8 0v4"/>',
  search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>',
  bell: '<path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 0 1-3.4 0"/>',
  bank: '<path d="M3 10 12 4l9 6"/><path d="M5 10v8"/><path d="M10 10v8"/><path d="M14 10v8"/><path d="M19 10v8"/><path d="M3 20h18"/>',
  check: '<path d="M5 12.5 10 17 19 7"/>',
  plus: '<path d="M12 5v14"/><path d="M5 12h14"/>',
  arrowRight: '<path d="M5 12h14"/><path d="m13 6 6 6-6 6"/>',
  shield: '<path d="M12 3 4 6v6c0 5 3.5 8 8 9 4.5-1 8-4 8-9V6z"/><path d="m9 12 2 2 4-4"/>',
  bolt: '<path d="M13 2 4 14h7l-1 8 9-12h-7z"/>',
  snow: '<path d="M12 2v20"/><path d="m4.9 6 14.2 12"/><path d="m4.9 18 14.2-12"/>',
  eye: '<path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>',
  cart: '<circle cx="9" cy="20" r="1.5"/><circle cx="18" cy="20" r="1.5"/><path d="M2 3h3l2.7 12.4a2 2 0 0 0 2 1.6h8.6a2 2 0 0 0 2-1.6L22 7H6"/>',
  train: '<rect x="5" y="3" width="14" height="14" rx="3"/><path d="M5 11h14"/><path d="m8 21 2-4"/><path d="m16 21-2-4"/>',
  cup: '<path d="M4 8h13v6a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5z"/><path d="M17 10h1.5a2.5 2.5 0 0 1 0 5H17"/><path d="M8 2v3"/><path d="M12 2v3"/>',
  film: '<rect x="3" y="4" width="18" height="16" rx="2"/><path d="M7 4v16"/><path d="M17 4v16"/><path d="M3 9h4"/><path d="M3 15h4"/><path d="M17 9h4"/><path d="M17 15h4"/>',
  wrench: '<path d="M14.7 6.3a4 4 0 0 0-5.4 5.4L3 18l3 3 6.3-6.3a4 4 0 0 0 5.4-5.4l-2.5 2.5-2.4-.6-.6-2.4z"/>',
  wifi: '<path d="M8.5 16.5a5 5 0 0 1 0-9"/><path d="M5 19.5a9.5 9.5 0 0 1 0-15"/><path d="M12 14a1.5 1.5 0 0 1 0-4"/>',
  logout: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><path d="m16 17 5-5-5-5"/><path d="M21 12H9"/>',
};

const wordmarkSvg = `<svg viewBox="0 0 32 32" aria-hidden="true"><rect width="32" height="32" rx="9" fill="#0a66ff"/><path d="M15 8.5a7.5 7.5 0 0 0 0 15z" fill="#fff"/><path d="M17.5 8.5a7.5 7.5 0 0 1 0 15z" fill="#fff" opacity=".55"/></svg>`;

const DumbPay = {
  icon(name) {
    return `<span class="icon"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">${icons[name] || ""}</svg></span>`;
  },

  hydrateIcons(root = document) {
    root.querySelectorAll("[data-icon]").forEach((element) => {
      element.outerHTML = DumbPay.icon(element.dataset.icon);
    });
    root.querySelectorAll("[data-wordmark]").forEach((element) => {
      element.innerHTML = `${wordmarkSvg}<span>dumbpay</span>`;
    });
  },

  initials(name) {
    return name.split(" ").map((part) => part[0]).join("").slice(0, 2);
  },

  avatar(person, size = 40, extraClass = "") {
    return `<span class="avatar ${extraClass}" style="--size:${size}px;--avatar:${person.avatar.color}" title="${DumbPay.escape(person.name)}"><span>${DumbPay.initials(person.name)}</span><img src="${person.avatar.photo}" alt="" loading="lazy" onerror="this.remove()"></span>`;
  },

  escape(text) {
    return String(text).replace(/[&<>"']/g, (character) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[character]);
  },

  money(cents, options = {}) {
    const formatted = (Math.abs(cents) / 100).toLocaleString("en-US", { style: "currency", currency: "USD" });
    if (options.signed) return `${cents < 0 ? "−" : "+"} ${formatted}`;
    return cents < 0 ? `−${formatted}` : formatted;
  },

  balanceMarkup(cents) {
    const negative = cents < 0;
    const [dollars, change] = (Math.abs(cents) / 100).toFixed(2).split(".");
    return `${negative ? "−" : ""}<sup>$</sup>${Number(dollars).toLocaleString("en-US")}<small>.${change}</small>`;
  },

  timeAgo(iso) {
    const minutes = Math.max(1, Math.round((Date.now() - new Date(iso).getTime()) / 60000));
    if (minutes < 60) return `${minutes}m`;
    const hours = Math.round(minutes / 60);
    if (hours < 24) return `${hours}h`;
    const days = Math.round(hours / 24);
    return days < 7 ? `${days}d` : new Date(iso).toLocaleDateString("en-US", { month: "short", day: "numeric" });
  },

  async api(path, options = {}) {
    const response = await fetch(path, {
      method: options.method || "GET",
      headers: options.body ? { "content-type": "application/json" } : {},
      body: options.body ? JSON.stringify(options.body) : undefined,
      credentials: "same-origin",
    });
    if (response.status === 401 && !options.allowAnonymous) {
      window.location.href = `/signin?next=${encodeURIComponent(window.location.pathname)}`;
      throw new Error("Sign in to continue.");
    }
    const payload = response.status === 204 ? null : await response.json().catch(() => null);
    if (!response.ok) throw new Error((payload && payload.message) || "Something went wrong. Try again.");
    return payload;
  },

  toast(message) {
    let toast = document.querySelector(".toast");
    if (!toast) {
      toast = document.createElement("div");
      toast.className = "toast";
      document.body.appendChild(toast);
    }
    toast.innerHTML = `${DumbPay.icon("check")}<span>${DumbPay.escape(message)}</span>`;
    toast.classList.add("show");
    clearTimeout(DumbPay.toastTimer);
    DumbPay.toastTimer = setTimeout(() => toast.classList.remove("show"), 3200);
  },

  async loadShell(activePage) {
    DumbPay.hydrateIcons();
    const me = await DumbPay.api("/api/me");
    document.querySelectorAll("[data-me-avatar]").forEach((element) => {
      element.innerHTML = DumbPay.avatar(me, Number(element.dataset.size || 40));
    });
    document.querySelectorAll("[data-me-name]").forEach((element) => (element.textContent = me.name));
    document.querySelectorAll("[data-me-handle]").forEach((element) => (element.textContent = `@${me.handle}`));
    document.querySelectorAll("[data-balance]").forEach((element) => (element.innerHTML = DumbPay.balanceMarkup(me.balanceCents)));
    document.querySelectorAll("[data-bank]").forEach((element) => (element.textContent = `Checking •••• ${me.bankLastFour}`));
    document.querySelectorAll(".side-nav a").forEach((link) => link.classList.toggle("active", link.dataset.page === activePage));
    const signOut = document.querySelector("[data-sign-out]");
    if (signOut) {
      signOut.addEventListener("click", async (event) => {
        event.preventDefault();
        await DumbPay.api("/api/session", { method: "DELETE", allowAnonymous: true });
        window.location.href = "/";
      });
    }
    DumbPay.api("/api/notifications").then((notifications) => {
      const unread = notifications.filter((notification) => notification.unread).length;
      document.querySelectorAll("[data-notification-count]").forEach((element) => {
        element.textContent = unread;
        element.hidden = unread === 0;
      });
    });
    const requests = await DumbPay.api("/api/requests");
    const count = document.querySelector("[data-request-count]");
    if (count) {
      count.textContent = requests.incoming.length;
      count.hidden = requests.incoming.length === 0;
    }
    return { me, requests };
  },
};

DumbPay.renderRequests = function (container, requests, direction, onChange) {
  if (!requests.length) {
    container.innerHTML = `<p class="empty">${direction === "incoming" ? "You're all caught up." : "No open requests."}</p>`;
    return;
  }
  container.innerHTML = requests
    .map((request) => {
      const person = direction === "incoming" ? request.requester : request.payer;
      const actions =
        direction === "incoming"
          ? `<div class="request-actions"><button class="button button-brand" data-pay="${request.id}">Pay</button><button class="button button-ghost" data-decline="${request.id}">Decline</button></div>`
          : `<p>Waiting on ${DumbPay.escape(person.name.split(" ")[0])} · ${DumbPay.timeAgo(request.createdAt)}</p>`;
      return `<div class="request-row">${DumbPay.avatar(person, 40)}<div><strong>${DumbPay.escape(person.name)}</strong><p>${DumbPay.escape(request.note)} · ${DumbPay.timeAgo(request.createdAt)}</p><div class="request-amount numeric">${DumbPay.money(request.amountCents)}</div>${direction === "incoming" ? actions : ""}</div></div>`;
    })
    .join("");
  container.querySelectorAll("[data-pay]").forEach((button) =>
    button.addEventListener("click", async () => {
      button.disabled = true;
      try {
        await DumbPay.api(`/api/requests/${button.dataset.pay}/pay`, { method: "POST" });
        DumbPay.toast("Paid. You're even.");
        onChange();
      } catch (failure) {
        DumbPay.toast(failure.message);
        button.disabled = false;
      }
    }),
  );
  container.querySelectorAll("[data-decline]").forEach((button) =>
    button.addEventListener("click", async () => {
      await DumbPay.api(`/api/requests/${button.dataset.decline}/decline`, { method: "POST" });
      onChange();
    }),
  );
};

DumbPay.refreshBalance = async function () {
  const me = await DumbPay.api("/api/me");
  document.querySelectorAll("[data-balance]").forEach((element) => (element.innerHTML = DumbPay.balanceMarkup(me.balanceCents)));
  document.querySelectorAll("[data-balance-plain]").forEach((element) => (element.textContent = DumbPay.money(me.balanceCents)));
  return me;
};

DumbPay.dayLabel = function (iso) {
  const date = new Date(iso);
  const today = new Date();
  const yesterday = new Date(Date.now() - 86400000);
  if (date.toDateString() === today.toDateString()) return "Today";
  if (date.toDateString() === yesterday.toDateString()) return "Yesterday";
  return date.toLocaleDateString("en-US", { weekday: "long", month: "long", day: "numeric" });
};
