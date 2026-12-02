
// =====================================
// QUIZ ARENA - THEME SWITCHER
// =====================================

const themeToggle = document.getElementById("themeToggle");
const themeIcon = document.getElementById("themeIcon");

// Load previously selected theme.
// Default theme is dark.
const savedTheme = localStorage.getItem("quizArenaTheme") || "dark";

// Apply theme
function applyTheme(theme) {
    document.documentElement.setAttribute("data-theme", theme);

    if (theme === "light") {
        themeIcon.textContent = "🌙";
        themeToggle.setAttribute("aria-label", "Switch to dark theme");
    } else {
        themeIcon.textContent = "☀️";
        themeToggle.setAttribute("aria-label", "Switch to light theme");
    }

    localStorage.setItem("quizArenaTheme", theme);
}

// Apply saved theme when page opens
applyTheme(savedTheme);

// Switch theme when button is clicked
themeToggle.addEventListener("click", function () {
    const currentTheme =
        document.documentElement.getAttribute("data-theme");

    const newTheme = currentTheme === "dark" ? "light" : "dark";

    applyTheme(newTheme);
});
