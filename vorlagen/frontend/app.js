// Ticket-App – statisches Frontend für die REST-API (vorlagen/openapi.yaml).
// Pflicht sind GET /tickets, GET /tickets/{id} und POST /tickets. PATCH (Status ändern) und
// DELETE sind optional: Fehlen sie in der API, meldet das Frontend das und arbeitet weiter.
(function () {
  "use strict";

  const API = (window.TICKET_API || "http://localhost:9080/api").replace(/\/$/, "");
  const STATUS_LABELS = { OPEN: "Offen", IN_PROGRESS: "In Arbeit", DONE: "Erledigt" };
  const PRIORITY_LABELS = { LOW: "Niedrig", MEDIUM: "Mittel", HIGH: "Hoch" };

  const state = { tickets: [], filter: "", search: "", current: null };
  const $ = (selector) => document.querySelector(selector);
  const $$ = (selector) => Array.from(document.querySelectorAll(selector));

  // ---------- HTTP ----------
  async function request(method, path, body) {
    const options = { method, headers: { Accept: "application/json" } };
    if (body !== undefined) {
      options.headers["Content-Type"] = "application/json";
      options.body = JSON.stringify(body);
    }
    let response;
    try {
      response = await fetch(API + path, options);
    } catch (e) {
      throw Object.assign(new Error("unreachable"), { unreachable: true });
    }
    const text = await response.text();
    let data = null;
    if (text) {
      try { data = JSON.parse(text); } catch (e) { data = text; }
    }
    if (!response.ok) {
      throw Object.assign(new Error("HTTP " + response.status), { status: response.status, data });
    }
    return { data, response };
  }

  // ---------- Anzeige ----------
  function showBanner(html) {
    const banner = $("#banner");
    banner.innerHTML = html;
    banner.hidden = !html;
  }

  let toastTimer;
  function toast(message) {
    const el = $("#toast");
    el.textContent = message;
    el.hidden = false;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { el.hidden = true; }, 3500);
  }

  function formatDate(value) {
    if (!value) return "";
    const date = new Date(value.length === 10 ? value + "T00:00:00" : value);
    return isNaN(date) ? value : date.toLocaleDateString("de-DE");
  }

  function isOverdue(ticket) {
    if (!ticket.dueDate || ticket.status === "DONE") return false;
    return new Date(ticket.dueDate + "T23:59:59") < new Date();
  }

  function card(ticket) {
    const el = document.createElement("button");
    el.type = "button";
    el.className = "card";
    el.draggable = true;
    el.dataset.id = ticket.id;
    el.dataset.priority = ticket.priority || "";
    const title = document.createElement("p");
    title.className = "card__title";
    title.textContent = ticket.title;
    const meta = document.createElement("div");
    meta.className = "card__meta";
    meta.append(badge("#" + shortId(ticket.id)));
    if (ticket.priority) meta.append(badge(PRIORITY_LABELS[ticket.priority] || ticket.priority));
    if (ticket.dueDate) {
      meta.append(badge("fällig " + formatDate(ticket.dueDate), isOverdue(ticket) ? "badge--overdue" : ""));
    }
    el.append(title, meta);
    el.addEventListener("click", () => openDetail(ticket.id));
    el.addEventListener("dragstart", (e) => e.dataTransfer.setData("text/plain", String(ticket.id)));
    return el;
  }

  // Die ID ist eine UUID – zum Anzeigen genügen ihre ersten acht Zeichen.
  function shortId(id) {
    return String(id).slice(0, 8);
  }

  function badge(text, extra) {
    const b = document.createElement("span");
    b.className = "badge" + (extra ? " " + extra : "");
    b.textContent = text;
    return b;
  }

  function render() {
    const search = state.search.toLowerCase();
    const visible = state.tickets.filter((t) =>
      !search || (t.title || "").toLowerCase().includes(search) || (t.description || "").toLowerCase().includes(search));
    for (const status of Object.keys(STATUS_LABELS)) {
      const column = document.querySelector(`[data-column="${status}"]`);
      column.hidden = Boolean(state.filter) && state.filter !== status;
      const list = document.querySelector(`[data-list="${status}"]`);
      list.replaceChildren();
      const items = visible.filter((t) => t.status === status);
      if (items.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty";
        empty.textContent = "Keine Tickets";
        list.append(empty);
      }
      items.forEach((t) => list.append(card(t)));
    }
    $$("[data-count]").forEach((el) => {
      const status = el.dataset.count;
      el.textContent = status ? state.tickets.filter((t) => t.status === status).length : state.tickets.length;
    });
  }

  // ---------- Laden ----------
  async function load() {
    try {
      // Der Filter geht an die API (GET /tickets?status=…), wie es die OpenAPI vorsieht.
      const query = state.filter ? "?status=" + encodeURIComponent(state.filter) : "";
      const { data } = await request("GET", "/tickets" + query);
      state.tickets = Array.isArray(data) ? data : [];
      showBanner("");
      if (state.filter) {
        // Für die Zähler der anderen Chips einmal ungefiltert nachladen.
        const all = await request("GET", "/tickets");
        const counts = Array.isArray(all.data) ? all.data : [];
        render();
        $$("[data-count]").forEach((el) => {
          const status = el.dataset.count;
          el.textContent = status ? counts.filter((t) => t.status === status).length : counts.length;
        });
        return;
      }
      render();
    } catch (e) {
      state.tickets = [];
      render();
      if (e.unreachable) {
        showBanner(`<strong>Die API ist nicht erreichbar.</strong> Läuft die Ticket-App unter <code>${API}</code>?
          Wenn ja, fehlt vermutlich die CORS-Freigabe für diesen Ursprung (<code>${location.origin}</code>) in der <code>server.xml</code>.`);
      } else if (e.status === 404) {
        showBanner(`<strong>GET ${API}/tickets liefert 404.</strong> Die REST-Ressource ist noch nicht umgesetzt – oder der Pfad weicht von der OpenAPI ab.`);
      } else {
        showBanner(`<strong>Fehler beim Laden:</strong> HTTP ${e.status}`);
      }
    }
  }

  // ---------- Detail ----------
  async function openDetail(id) {
    try {
      const { data } = await request("GET", "/tickets/" + id);
      state.current = data;
      $("#drawer-id").textContent = "#" + shortId(data.id) + " · angelegt " + formatDate(data.createdAt);
      $("#drawer-title").textContent = data.title;
      const meta = $("#drawer-meta");
      meta.replaceChildren(badge(STATUS_LABELS[data.status] || data.status));
      if (data.priority) meta.append(badge("Priorität " + (PRIORITY_LABELS[data.priority] || data.priority)));
      if (data.dueDate) meta.append(badge("fällig " + formatDate(data.dueDate), isOverdue(data) ? "badge--overdue" : ""));
      $("#drawer-desc").textContent = data.description || "Keine Beschreibung.";
      $("#drawer-status").value = data.status;
      $("#drawer").setAttribute("aria-hidden", "false");
      $("#drawer .drawer__close").focus();
    } catch (e) {
      toast(e.status === 404 ? "Ticket nicht gefunden (404)." : "Ticket konnte nicht geladen werden.");
    }
  }

  function closeDetail() {
    $("#drawer").setAttribute("aria-hidden", "true");
    state.current = null;
  }

  async function changeStatus(id, status) {
    try {
      await request("PATCH", "/tickets/" + id, { status });
      toast("Status geändert: " + STATUS_LABELS[status]);
      await load();
      if (state.current && state.current.id === id) openDetail(id);
    } catch (e) {
      // Fehlt die Methode, antwortet Jakarta REST mit 405 Method Not Allowed.
      if ([405, 501].includes(e.status)) {
        toast("Status ändern (PATCH) ist in der API noch nicht umgesetzt – optional.");
      } else {
        toast("Status konnte nicht geändert werden (HTTP " + (e.status || "?") + ").");
      }
      if (state.current) $("#drawer-status").value = state.current.status;
    }
  }

  async function deleteCurrent() {
    if (!state.current) return;
    const id = state.current.id;
    if (!confirm("Ticket #" + shortId(id) + " wirklich löschen?")) return;
    try {
      await request("DELETE", "/tickets/" + id);
      toast("Ticket #" + shortId(id) + " gelöscht.");
      closeDetail();
      await load();
    } catch (e) {
      toast([405, 501].includes(e.status)
        ? "Löschen (DELETE) ist in der API noch nicht umgesetzt – optional."
        : "Ticket konnte nicht gelöscht werden (HTTP " + (e.status || "?") + ").");
    }
  }

  // ---------- Anlegen ----------
  function clearErrors() { $$("#create-form [data-error]").forEach((el) => { el.textContent = ""; }); }

  function showViolations(problem) {
    const violations = (problem && problem.violations) || [];
    if (violations.length === 0) {
      $('#create-form [data-error=""]').textContent =
        (problem && (problem.detail || problem.title)) || "Das Ticket ist ungültig.";
      return;
    }
    violations.forEach((v) => {
      // Das Feld kann als Pfad kommen (z. B. "create.ticket.title") – das letzte Glied zählt.
      const field = String(v.field || "").split(".").pop();
      const el = document.querySelector(`#create-form [data-error="${field}"]`) ||
        document.querySelector('#create-form [data-error=""]');
      el.textContent = (el.textContent ? el.textContent + " " : "") + v.message;
    });
  }

  async function submitCreate(event) {
    event.preventDefault();
    clearErrors();
    const form = event.target;
    const body = {
      title: form.title.value.trim(),
      description: form.description.value.trim() || null,
      priority: form.priority.value || null,
      dueDate: form.dueDate.value || null
    };
    try {
      const { data, response } = await request("POST", "/tickets", body);
      $("#create-dialog").close();
      form.reset();
      toast("Ticket #" + (data && shortId(data.id)) + " angelegt" + (response.headers.get("Location") ? " – Location: " + response.headers.get("Location") : "."));
      await load();
    } catch (e) {
      if (e.status === 400) showViolations(e.data);
      else if (e.unreachable) $('#create-form [data-error=""]').textContent = "Die API ist nicht erreichbar.";
      else $('#create-form [data-error=""]').textContent = "Anlegen fehlgeschlagen (HTTP " + e.status + ").";
    }
  }

  // ---------- Verdrahtung ----------
  function init() {
    $("#api-base").textContent = API;
    $$(".chip").forEach((chip) => chip.addEventListener("click", () => {
      state.filter = chip.dataset.status;
      $$(".chip").forEach((c) => c.setAttribute("aria-pressed", String(c === chip)));
      load();
    }));
    $("#search").addEventListener("input", (e) => { state.search = e.target.value; render(); });
    $("#reload").addEventListener("click", load);
    $("#new-ticket").addEventListener("click", () => { clearErrors(); $("#create-dialog").showModal(); });
    $("#create-form").addEventListener("submit", submitCreate);
    $("#create-form [data-cancel]").addEventListener("click", () => $("#create-dialog").close());
    $("#drawer").addEventListener("click", (e) => {
      if (e.target.id === "drawer" || e.target.closest("[data-close]")) closeDetail();
    });
    document.addEventListener("keydown", (e) => { if (e.key === "Escape") closeDetail(); });
    $("#drawer-status").addEventListener("change", (e) => {
      if (state.current) changeStatus(state.current.id, e.target.value);
    });
    $("#drawer-delete").addEventListener("click", deleteCurrent);
    $$(".column").forEach((column) => {
      column.addEventListener("dragover", (e) => { e.preventDefault(); column.classList.add("is-drop-target"); });
      column.addEventListener("dragleave", () => column.classList.remove("is-drop-target"));
      column.addEventListener("drop", (e) => {
        e.preventDefault();
        column.classList.remove("is-drop-target");
        const id = e.dataTransfer.getData("text/plain");
        const ticket = state.tickets.find((t) => t.id === id);
        if (ticket && ticket.status !== column.dataset.column) changeStatus(id, column.dataset.column);
      });
    });
    load();
  }

  init();
})();
