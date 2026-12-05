DumbPay.hydrateIcons();
if (new URLSearchParams(window.location.search).get("menu") === "open") {
  document.querySelector(".mega")?.classList.add("open");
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
