const preferenceLabels = {
  payments: ["Payments received", "When someone pays you"],
  requests: ["Requests and reminders", "When someone asks you to pay"],
  card: ["Card purchases", "Every time your DumbPay Card is used"],
  product: ["News and offers", "New features and occasional tips"],
};

function renderSettings(settings) {
  document.getElementById("setting-name").value = settings.name;
  document.getElementById("setting-email").value = settings.email;
  document.getElementById("setting-phone").value = settings.phone;
  document.getElementById("setting-since").value = new Date(settings.memberSince).toLocaleDateString("en-US", { month: "long", year: "numeric" });
  document.querySelectorAll("#visibility-cards [data-visibility]").forEach((card) => card.classList.toggle("selected", card.dataset.visibility === settings.defaultVisibility));
  document.getElementById("notification-settings").innerHTML = Object.entries(preferenceLabels)
    .map(([key, [title, description]]) => `<div class="setting-row"><div><strong>${title}</strong><span>${description}</span></div><button type="button" class="switch ${settings.notificationPreferences[key] ? "" : "off"}" data-preference="${key}" aria-label="${title}"></button></div>`)
    .join("");
  document.querySelectorAll("[data-preference]").forEach((toggle) =>
    toggle.addEventListener("click", async () => {
      const enabled = toggle.classList.contains("off");
      toggle.classList.toggle("off", !enabled);
      await DumbPay.api("/api/settings", { method: "PUT", body: { notificationPreferences: { [toggle.dataset.preference]: enabled } } });
      DumbPay.toast("Notification settings saved");
    }),
  );
}

document.getElementById("profile-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const settings = await DumbPay.api("/api/settings", {
    method: "PUT",
    body: {
      name: document.getElementById("setting-name").value,
      email: document.getElementById("setting-email").value,
      phone: document.getElementById("setting-phone").value,
    },
  });
  document.querySelectorAll("[data-me-name]").forEach((element) => (element.textContent = settings.name));
  DumbPay.toast("Profile saved");
});

document.querySelectorAll("#visibility-cards [data-visibility]").forEach((card) =>
  card.addEventListener("click", async () => {
    renderSettings(await DumbPay.api("/api/settings", { method: "PUT", body: { defaultVisibility: card.dataset.visibility } }));
    DumbPay.toast("Privacy default saved");
  }),
);

document.querySelectorAll("[data-toggle]").forEach((toggle) => toggle.addEventListener("click", () => toggle.classList.toggle("off")));

DumbPay.loadShell("settings").then(async () => renderSettings(await DumbPay.api("/api/settings")));
