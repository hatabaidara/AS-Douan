const byId = (id) => document.getElementById(id);
let adminToken = sessionStorage.getItem("adminToken") || "";
let editId = null;
let currentPhotoBase64 = "";

async function api(path, options = {}) {
  const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  if (adminToken) headers["X-Admin-Token"] = adminToken;
  const res = await fetch(path, { ...options, headers });
  const data = await res.json().catch(() => ({}));
  if (res.status === 401) {
    sessionStorage.removeItem("adminToken");
    window.location.href = "/";
    throw new Error("Session admin expirée.");
  }
  if (!res.ok) throw new Error(data.message || "Erreur serveur");
  return data;
}

function setStatus(text, ok = false) {
  const el = byId("status");
  el.textContent = text;
  el.className = ok ? "small mt-2 text-success" : "small mt-2 text-danger";
}

function payloadFromForm() {
  return {
    nom: byId("nom").value.trim(),
    prenom: byId("prenom").value.trim(),
    age: Number(byId("age").value),
    ville: byId("ville").value.trim(),
    email: byId("email").value.trim(),
    telephone: byId("telephone").value.trim(),
    numeroLicence: byId("numeroLicence").value.trim(),
    photoBase64: currentPhotoBase64,
  };
}

function fillForm(member) {
  byId("nom").value = member.nom;
  byId("prenom").value = member.prenom;
  byId("age").value = member.age;
  byId("ville").value = member.ville;
  byId("email").value = member.email || "";
  byId("telephone").value = member.telephone;
  byId("numeroLicence").value = member.numeroLicence;
  currentPhotoBase64 = member.photoBase64 || "";
  renderPhotoPreview(currentPhotoBase64);
  editId = member.id;
  byId("form").querySelector("button[type='submit']").textContent = "Mettre à jour";
}

function resetForm() {
  byId("form").reset();
  currentPhotoBase64 = "";
  renderPhotoPreview("");
  editId = null;
  byId("form").querySelector("button[type='submit']").textContent = "S'inscrire";
}

function renderPhotoPreview(base64) {
  const img = byId("photoPreview");
  if (!base64) {
    img.style.display = "none";
    img.src = "";
    return;
  }
  img.src = base64;
  img.style.display = "inline-block";
}

function fileToDataUrl(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result || ""));
    reader.onerror = () => reject(new Error("Lecture photo impossible."));
    reader.readAsDataURL(file);
  });
}

function escapeHtml(s) {
  return String(s ?? "").replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;");
}

function renderRows(members) {
  const rows = byId("rows");
  rows.innerHTML = "";
  members.forEach((m, i) => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${i + 1}</td>
      <td>${escapeHtml(m.nom)}</td>
      <td>${escapeHtml(m.prenom)}</td>
      <td>${m.age}</td>
      <td>${escapeHtml(m.ville)}</td>
      <td>${escapeHtml(m.email || "")}</td>
      <td>${escapeHtml(m.telephone)}</td>
      <td>${escapeHtml(m.numeroLicence)}</td>
      <td>${m.photoBase64 ? `<img src="${m.photoBase64}" alt="photo" style="width:40px;height:40px;object-fit:cover;border-radius:6px;">` : ""}</td>
      <td>
        <button class="btn btn-sm btn-warning me-1" data-edit="${m.id}">Modifier</button>
        <button class="btn btn-sm btn-danger" data-del="${m.id}">Supprimer</button>
      </td>
    `;
    rows.appendChild(tr);
  });

  rows.querySelectorAll("button[data-edit]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const id = Number(btn.dataset.edit);
      const all = await api("/api/membres");
      const member = all.find((x) => x.id === id);
      if (member) fillForm(member);
    });
  });

  rows.querySelectorAll("button[data-del]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      if (!adminToken) {
        setStatus("Connecte-toi en admin pour supprimer.");
        return;
      }
      const id = Number(btn.dataset.del);
      if (!confirm("Supprimer ce membre ?")) return;
      try {
        await api(`/api/membres/${id}`, { method: "DELETE" });
        setStatus("Membre supprimé.", true);
        await refresh();
      } catch (err) {
        setStatus(err.message);
      }
    });
  });
}

async function refresh(query = "") {
  const [count, members] = await Promise.all([
    api("/api/membres/count"),
    api(`/api/membres${query ? `?q=${encodeURIComponent(query)}` : ""}`),
  ]);
  byId("count").textContent = count.total ?? 0;
  renderRows(members);
}

byId("searchBtn").addEventListener("click", () => {
  const q = byId("searchInput").value.trim();
  refresh(q).catch((err) => setStatus(err.message));
});

byId("searchInput").addEventListener("keydown", (e) => {
  if (e.key === "Enter") {
    e.preventDefault();
    byId("searchBtn").click();
  }
});

byId("form").addEventListener("submit", async (e) => {
  e.preventDefault();
  if (!adminToken) {
    setStatus("Connecte-toi en admin avant d'ajouter/modifier.");
    return;
  }
  const selectedFile = byId("photo").files && byId("photo").files[0] ? byId("photo").files[0] : null;
  if (selectedFile) {
    try {
      currentPhotoBase64 = await fileToDataUrl(selectedFile);
      renderPhotoPreview(currentPhotoBase64);
    } catch (err) {
      setStatus(err.message);
      return;
    }
  }
  const payload = payloadFromForm();
  try {
    if (editId) {
      await api(`/api/membres/${editId}`, { method: "PUT", body: JSON.stringify(payload) });
      setStatus("Membre modifié.", true);
    } else {
      await api("/api/membres", { method: "POST", body: JSON.stringify(payload) });
      setStatus("Membre enregistré.", true);
    }
    resetForm();
    await refresh(byId("searchInput").value.trim());
  } catch (err) {
    setStatus(err.message);
  }
});

byId("photo").addEventListener("change", async (e) => {
  const file = e.target.files && e.target.files[0] ? e.target.files[0] : null;
  if (!file) {
    return;
  }
  try {
    currentPhotoBase64 = await fileToDataUrl(file);
    renderPhotoPreview(currentPhotoBase64);
  } catch (err) {
    setStatus(err.message);
  }
});

byId("logoutBtn").addEventListener("click", () => {
  sessionStorage.removeItem("adminToken");
  window.location.href = "/";
});

if (!adminToken) {
  window.location.href = "/";
} else {
  refresh().catch((err) => setStatus(err.message));
}
