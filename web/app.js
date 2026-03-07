const byId = (id) => document.getElementById(id);

const state = {
  members: [],
  payments: [],
};

const msg = byId("msg");
const msgText = byId("msgText");

function notify(text) {
  msgText.textContent = text;
  msg.showModal();
}

async function api(path, options = {}) {
  const res = await fetch(path, options);
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.error || "Request failed");
  }
  return data;
}

function formData(obj) {
  const p = new URLSearchParams();
  Object.entries(obj).forEach(([k, v]) => p.set(k, v ?? ""));
  return p;
}

async function refreshHealth() {
  const health = byId("health");
  try {
    await api("/api/health");
    health.textContent = "API OK";
    health.style.background = "rgba(23,114,69,0.35)";
  } catch {
    health.textContent = "API DOWN";
    health.style.background = "rgba(169,32,32,0.4)";
  }
}

function fillMemberForm(m) {
  byId("memberId").value = m.id;
  byId("mNom").value = m.nom;
  byId("mPrenom").value = m.prenom;
  byId("mTel").value = m.telephone;
  byId("mMens").value = m.mensualite;
  byId("mPhoto").value = m.photo || "";
}

function resetMemberForm() {
  byId("memberId").value = "";
  byId("memberForm").reset();
}

function fillPaymentForm(p) {
  byId("paymentId").value = p.id;
  byId("pMemberId").value = p.memberId;
  byId("pAmount").value = p.amount;
  byId("pStatus").value = p.status;
  byId("pMode").value = p.mode;
  byId("pMonth").value = p.month;
}

function resetPaymentForm() {
  byId("paymentId").value = "";
  byId("paymentForm").reset();
  byId("pMonth").value = new Date().toISOString().slice(0, 7);
  byId("pStatus").value = "Paye";
}

function renderMembers() {
  const rows = byId("memberRows");
  rows.innerHTML = "";
  state.members.forEach((m) => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${m.id}</td>
      <td>${m.licenceNumber}</td>
      <td>${m.nom}</td>
      <td>${m.prenom}</td>
      <td>${m.telephone}</td>
      <td>${m.mensualite}</td>
      <td>${m.dateInscription || ""}</td>
      <td>
        <button data-edit="${m.id}" class="secondary">Edit</button>
        <button data-del="${m.id}" class="delete">Del</button>
      </td>
    `;
    rows.appendChild(tr);
  });

  rows.querySelectorAll("button[data-edit]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const id = Number(btn.dataset.edit);
      const m = state.members.find((x) => x.id === id);
      if (m) fillMemberForm(m);
    });
  });

  rows.querySelectorAll("button[data-del]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const id = Number(btn.dataset.del);
      if (!confirm("Supprimer ce membre ?")) return;
      try {
        await api(`/api/members/${id}`, { method: "DELETE" });
        await loadMembers();
      } catch (e) {
        notify(e.message);
      }
    });
  });
}

function renderPayments() {
  const rows = byId("paymentRows");
  rows.innerHTML = "";
  state.payments.forEach((p) => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${p.id}</td>
      <td>${p.memberId}</td>
      <td>${p.amount}</td>
      <td>${p.status}</td>
      <td>${p.mode}</td>
      <td>${p.month}</td>
      <td>${p.date || ""}</td>
      <td>
        <button data-edit="${p.id}" class="secondary">Edit</button>
        <button data-del="${p.id}" class="delete">Del</button>
      </td>
    `;
    rows.appendChild(tr);
  });

  rows.querySelectorAll("button[data-edit]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const id = Number(btn.dataset.edit);
      const p = state.payments.find((x) => x.id === id);
      if (p) fillPaymentForm(p);
    });
  });

  rows.querySelectorAll("button[data-del]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const id = Number(btn.dataset.del);
      if (!confirm("Supprimer ce paiement ?")) return;
      try {
        await api(`/api/payments/${id}`, { method: "DELETE" });
        await loadPayments();
      } catch (e) {
        notify(e.message);
      }
    });
  });
}

async function loadMembers() {
  const q = byId("memberSearch").value.trim();
  state.members = await api(`/api/members${q ? `?q=${encodeURIComponent(q)}` : ""}`);
  renderMembers();
}

async function loadPayments() {
  const q = byId("paymentSearch").value.trim();
  state.payments = await api(`/api/payments${q ? `?q=${encodeURIComponent(q)}` : ""}`);
  renderPayments();
}

byId("memberForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const id = byId("memberId").value;
  const payload = formData({
    nom: byId("mNom").value,
    prenom: byId("mPrenom").value,
    telephone: byId("mTel").value,
    mensualite: byId("mMens").value,
    photo: byId("mPhoto").value,
  });

  try {
    if (id) {
      await api(`/api/members/${id}`, { method: "PUT", body: payload });
    } else {
      await api("/api/members", { method: "POST", body: payload });
    }
    resetMemberForm();
    await loadMembers();
  } catch (err) {
    notify(err.message);
  }
});

byId("paymentForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const id = byId("paymentId").value;
  const payload = formData({
    memberId: byId("pMemberId").value,
    amount: byId("pAmount").value,
    status: byId("pStatus").value,
    mode: byId("pMode").value,
    month: byId("pMonth").value,
  });

  try {
    if (id) {
      await api(`/api/payments/${id}`, { method: "PUT", body: payload });
    } else {
      await api("/api/payments", { method: "POST", body: payload });
    }
    resetPaymentForm();
    await loadPayments();
  } catch (err) {
    notify(err.message);
  }
});

byId("memberRefresh").addEventListener("click", () => loadMembers().catch((e) => notify(e.message)));
byId("paymentRefresh").addEventListener("click", () => loadPayments().catch((e) => notify(e.message)));
byId("memberSearch").addEventListener("input", () => loadMembers().catch((e) => notify(e.message)));
byId("paymentSearch").addEventListener("input", () => loadPayments().catch((e) => notify(e.message)));
byId("memberReset").addEventListener("click", resetMemberForm);
byId("paymentReset").addEventListener("click", resetPaymentForm);

(async function init() {
  resetPaymentForm();
  await refreshHealth();
  await loadMembers();
  await loadPayments();
})();
