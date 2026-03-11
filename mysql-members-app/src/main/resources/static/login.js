const byId = (id) => document.getElementById(id);

function setAdminStatus(text, ok = false) {
  const el = byId("adminStatus");
  el.textContent = text;
  el.className = ok ? "small mt-2 text-success" : "small mt-2 text-danger";
}

async function loginAdmin(username, password) {
  const res = await fetch("/api/admin/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ username, password }),
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.message || "Identifiants invalides.");
  }
  return data;
}

byId("adminForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const username = byId("adminUsername").value.trim();
  const password = byId("adminPassword").value;
  try {
    const data = await loginAdmin(username, password);
    sessionStorage.setItem("adminToken", data.token);
    byId("adminPassword").value = "";
    setAdminStatus("Connexion réussie.", true);
    window.location.href = "/app.html";
  } catch (err) {
    setAdminStatus(err.message);
  }
});
