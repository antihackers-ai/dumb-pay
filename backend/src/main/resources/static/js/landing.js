DumbPay.hydrateIcons();
if (new URLSearchParams(window.location.search).get("menu") === "open") {
  document.querySelector(".mega")?.classList.add("open");
  if (window.innerWidth < 1024) document.body.classList.add("drawer-open");
}

const helpSearch = document.getElementById("help-search");
if (helpSearch) {
  helpSearch.addEventListener("input", () => {
    const query = helpSearch.value.trim().toLowerCase();
    document.querySelectorAll("#article-list a").forEach((article) => {
      article.hidden = query.length > 0 && !article.textContent.toLowerCase().includes(query);
    });
  });
}

const menuToggle = document.querySelector("[data-menu-toggle]");
if (menuToggle) {
  menuToggle.addEventListener("click", () => {
    const open = document.body.classList.toggle("drawer-open");
    menuToggle.setAttribute("aria-expanded", String(open));
  });
}
