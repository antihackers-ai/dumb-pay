const landingPeople = {
  "maya-chen": ["Maya Chen", "#0B6BFF"],
  "jordan-reyes": ["Jordan Reyes", "#0F766E"],
  "priya-patel": ["Priya Patel", "#7C3AED"],
  "sam-okafor": ["Sam Okafor", "#B45309"],
  "lena-fischer": ["Lena Fischer", "#BE123C"],
  "zoe-alvarez": ["Zoe Alvarez", "#C2410C"],
  "ava-martin": ["Ava Martin", "#047857"],
  "theo-brooks": ["Theo Brooks", "#1D4ED8"],
};

function landingPerson(handle) {
  const [name, color] = landingPeople[handle];
  return { name, avatar: { photo: `/images/photos/avatar-${handle}.jpg`, color } };
}

DumbPay.hydrateIcons();
document.querySelectorAll("[data-person]").forEach((element) => {
  element.outerHTML = DumbPay.avatar(landingPerson(element.dataset.person), Number(element.dataset.size || 40));
});
document.querySelectorAll("[data-people]").forEach((element) => {
  const size = Number(element.dataset.size || 40);
  element.innerHTML = element.dataset.people.split(",").map((handle) => DumbPay.avatar(landingPerson(handle), size)).join("");
});

const helpSearch = document.getElementById("help-search");
if (helpSearch) {
  helpSearch.addEventListener("input", () => {
    const query = helpSearch.value.trim().toLowerCase();
    document.querySelectorAll("#article-list a").forEach((article) => {
      article.hidden = query.length > 0 && !article.textContent.toLowerCase().includes(query);
    });
  });
}
