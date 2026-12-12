const DeskFlow = (() => {
  const API = {
    login: "/api/auth/login",
    signup: "/api/auth/signup",
    products: "/api/products/all",
    productAdd: "/api/products/add",
    customers: "/api/customers/check",
    purchases: "/api/purchases",
    income: "/api/income",
    invoice: "/api/invoice",
    profile: "/api/user/profile",
  };
  const $ = (s, root = document) => root.querySelector(s);
  const $$ = (s, root = document) => [...root.querySelectorAll(s)];
  const money = (v) =>
      new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2,
      }).format(Number(v) || 0);
  const esc = (v) =>
      String(v ?? "").replace(
          /[&<>"']/g,
          (c) =>
              ({
                "&": "&amp;",
                "<": "&lt;",
                ">": "&gt;",
                '"': "&quot;",
                "'": "&#39;",
              })[c],
      );
  const token = () => localStorage.getItem("deskflow_token");
  const alertBox = (message, type = "danger", id = "globalAlert") => {
    const el = document.getElementById(id);
    if (!el) return;
    el.className = `alert alert-${type}`;
    el.textContent = message;
    el.classList.remove("d-none");
  };
  const clearAlert = (id) => {
    const el = document.getElementById(id);
    if (el) el.classList.add("d-none");
  };
  const formatDateTime = (v) => {
    if (!v) return "—";
    const d = new Date(v);
    return isNaN(d)
        ? String(v)
        : d.toLocaleString("en-IN", {
          day: "2-digit",
          month: "short",
          year: "numeric",
          hour: "2-digit",
          minute: "2-digit",
        });
  };
  const getPaymentStatusFromBalance = (total, paid) => {
    const balance = Number(total || 0) - Number(paid || 0);
    return balance > 0 ? "PENDING" : "PAID";
  };
  async function request(url, options = {}) {
    const headers = {
      "Content-Type": "application/json",
      ...(options.headers || {}),
    };
    if (token()) headers.Authorization = `Bearer ${token()}`;
    const response = await fetch(url, { ...options, headers });
    if (response.status === 401 || response.status === 403) {
      if (token()) {
        localStorage.removeItem("deskflow_token");
      }
      if (!location.pathname.startsWith("/login")) location.href = "/login";
      throw new Error("Your session has expired. Please sign in again.");
    }
    const contentType = response.headers.get("content-type") || "";
    const body = contentType.includes("application/json")
        ? await response.json()
        : await response.text();
    if (!response.ok) {
      const message =
          typeof body === "string"
              ? body
              : body.message || body.error || `Request failed (${response.status})`;
      throw new Error(message);
    }
    return body;
  }
  const get = (url) => request(url);
  const post = (url, data) =>
      request(url, { method: "POST", body: JSON.stringify(data) });
  const put = (url, data) =>
      request(url, { method: "PUT", body: JSON.stringify(data) });
  const del = (url) => request(url, { method: "DELETE" });
  function setBusy(button, busy, label = "Please wait…") {
    if (!button) return;
    if (busy) {
      button.dataset.original = button.innerHTML;
      button.disabled = true;
      button.innerHTML = label;
    } else {
      button.disabled = false;
      button.innerHTML = button.dataset.original || "Submit";
    }
  }
  function bindLogin() {
    const form = $("#loginForm");
    if (!form) return;
    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      clearAlert("authAlert");
      if (!form.reportValidity()) return;
      const button = $("#loginButton");
      setBusy(button, true);
      try {
        const result = await post(API.login, {
          username: form.username.value.trim(),
          password: form.password.value,
        });
        // Accept common token property names. Match this to AuthService's actual response if different.

        const jwt =
            result?.token ||
            result?.accessToken ||
            result?.jwt ||
            result?.access_token;
        if (jwt) {
          localStorage.setItem("deskflow_token", jwt);
          location.href = "/app";
        } else if (result?.requiresOtp || result?.otpRequired) {
          sessionStorage.setItem(
              "deskflow_username",
              form.username.value.trim(),
          );
          alertBox(
              "OTP verification is required by the server. Complete verification through your configured OTP flow.",
              "warning",
              "authAlert",
          );
        } else if (result?.firstLogin) {
          sessionStorage.setItem(
              "deskflow_username",
              form.username.value.trim(),
          );
          alertBox(
              "First login detected. Your backend first-login password reset flow needs to be completed.",
              "warning",
              "authAlert",
          );
        } else {
          alertBox(
              result?.message ||
              "Login succeeded but no JWT token was found in the response. Check the AuthService response field name.",
              "warning",
              "authAlert",
          );
        }
      } catch (err) {
        alertBox(err.message, "danger", "authAlert");
      } finally {
        setBusy(button, false);
      }
    });
  }
  function bindSignup() {
    const form = $("#signupForm");
    if (!form) return;
    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      clearAlert("authAlert");
      if (!form.reportValidity()) return;
      const data = Object.fromEntries(new FormData(form).entries());
      try {
        const result = await post(API.signup, data);
        alertBox(
            result?.message || "Account created. You can now sign in.",
            "success",
            "authAlert",
        );
        form.reset();
      } catch (err) {
        alertBox(err.message, "danger", "authAlert");
      }
    });
  }
  async function loadDashboard() {
    const [today, weekly, monthly, pending, recent, days] =
        await Promise.allSettled([
          get(`${API.income}/today`),
          get(`${API.income}/weekly`),
          get(`${API.income}/monthly`),
          get(`${API.purchases}/pending-tasks`),
          get(`${API.purchases}/getAllTasks`),
          get(`${API.income}/last7days`),
        ]);
    const val = (r) => (r.status === "fulfilled" ? r.value : null);
    $("#metricToday").textContent =
        val(today) == null ? "—" : money(val(today));
    $("#metricWeekly").textContent =
        val(weekly) == null ? "—" : money(val(weekly));
    $("#metricMonthly").textContent =
        val(monthly) == null ? "—" : money(val(monthly));
    const pend = val(pending);
    $("#metricPending").textContent = Array.isArray(pend) ? pend.length : "—";
    renderTasks(
        $("#dashboardTasks"),
        Array.isArray(pend) ? pend.slice(0, 5) : [],
    );
    renderPurchaseRows(
        $("#recentPurchases"),
        Array.isArray(val(recent)) ? val(recent).slice(0, 8) : [],
        true,
    );
    const data = val(days);
    if (data && window.Chart) {
      const entries = Object.entries(data).sort(([a], [b]) =>
          a.localeCompare(b),
      );
      if (window.incomeChartInstance) window.incomeChartInstance.destroy();
      window.incomeChartInstance = new Chart($("#incomeChart"), {
        type: "line",
        data: {
          labels: entries.map((x) =>
              new Date(x[0] + "T00:00:00").toLocaleDateString("en-IN", {
                day: "2-digit",
                month: "short",
              }),
          ),
          datasets: [
            {
              data: entries.map((x) => Number(x[1]) || 0),
              borderColor: "#3659d9",
              backgroundColor: "rgba(54,89,217,.10)",
              fill: true,
              tension: 0.38,
              pointRadius: 3,
              pointBackgroundColor: "#3659d9",
            },
          ],
        },
        options: {
          responsive: true,
          plugins: { legend: { display: false } },
          scales: {
            y: {
              beginAtZero: true,
              grid: { color: "#eef1f6" },
              ticks: { callback: (v) => "₹" + v },
            },
            x: { grid: { display: false } },
          },
        },
      });
    }
  }
  function renderPurchaseRows(tbody, rows, compact = false) {
    if (!tbody) return;
    if (!rows.length) {
      tbody.innerHTML = `<tr><td colspan="${compact ? 5 : 7}" class="text-center text-secondary py-4">No records found.</td></tr>`;
      return;
    }
    tbody.innerHTML = rows
        .map(
            (x) =>
                `<tr><td>#${esc(x.purchaseId)}</td><td>${esc(x.customerName || "—")}</td><td>${compact ? money(x.price) : esc(x.phoneNumber || "—")}</td>${compact ? `<td>${money(x.balance)}</td><td>${esc(formatDate(x.dte_created))}</td>` : `<td>${money(x.price)}</td><td>${money(x.balance)}</td><td>${esc(formatDate(x.dte_created))}</td><td><button class="table-action" data-purchase-view="${esc(x.purchaseId)}">View</button></td>`}</tr>`,
        )
        .join("");
  }
  function renderTasks(container, rows) {
    if (!container) return;
    container.innerHTML = rows.length
        ? rows
            .map(
                (x) =>
                    `<div class="task-row"><div><strong>${esc(x.customerName || "Customer")} · #${esc(x.purchaseId)}</strong><small>${esc(x.phoneNumber || "No phone")} · Balance ${money(x.balance)}</small></div><span class="badge-soft badge-amber align-self-center">Pending</span></div>`,
            )
            .join("")
        : `<div class="empty-state">No pending tasks. You're all caught up.</div>`;
  }
  const formatDate = (v) => {
    if (!v) return "—";
    const d = new Date(v);
    return isNaN(d)
        ? String(v)
        : d.toLocaleDateString("en-IN", {
          day: "2-digit",
          month: "short",
          year: "numeric",
        });
  };
  async function loadProducts() {
    const rows = await get(API.products);
    window.productCache = Array.isArray(rows) ? rows : [];
    renderProducts(window.productCache);
  }
  function renderProducts(rows) {
    const tbody = $("#productsTable");
    if (!tbody) return;
    const q = ($("#productFilter")?.value || "").toLowerCase();
    const filtered = rows.filter((p) =>
        (p.productName || "").toLowerCase().includes(q),
    );
    $("#productCount").textContent = `${filtered.length} products`;
    tbody.innerHTML = filtered.length
        ? filtered
            .map(
                (p) =>
                    `<tr><td class="fw-semibold">${esc(p.productName)}</td><td>${money(p.price)}</td><td>${esc(p.updatedBy || "—")}</td><td><span class="badge-soft ${p.isActive ? "badge-green" : "badge-amber"}">${p.isActive ? "Active" : "Inactive"}</span></td><td class="text-end"><button class="table-action" data-product-edit="${p.productId}">Edit</button><button class="table-action text-danger" data-product-delete="${p.productId}">Delete</button></td></tr>`,
            )
            .join("")
        : `<tr><td colspan="5" class="text-center text-secondary py-4">No products found.</td></tr>`;
  }
  function bindProductForm() {
    const form = $("#productForm");
    if (!form) return;
    $("#addProductBtn")?.addEventListener("click", () => {
      form.reset();
      form.productId.value = "";
      $("#productModalTitle").textContent = "Add product";
    });
    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      if (!form.reportValidity()) return;
      const id = form.productId.value;
      const payload = {
        productName: form.productName.value.trim(),
        price: Number(form.price.value),
      };
      try {
        if (id)
          await put(`/api/products/update/${id}`, {
            ...payload,
            productId: Number(id),
          });
        else await post(API.productAdd, payload);
        bootstrap.Modal.getOrCreateInstance($("#productModal")).hide();
        await loadProducts();
        alertBox("Product saved successfully.", "success");
      } catch (err) {
        alertBox(err.message);
      }
    });
    $("#productFilter")?.addEventListener("input", () =>
        renderProducts(window.productCache || []),
    );
    $("#productsTable")?.addEventListener("click", async (e) => {
      const edit = e.target.closest("[data-product-edit]"),
          remove = e.target.closest("[data-product-delete]");
      if (edit) {
        const p = window.productCache.find(
            (x) => String(x.productId) === edit.dataset.productEdit,
        );
        if (!p) return;
        form.productId.value = p.productId;
        form.productName.value = p.productName;
        form.price.value = p.price;
        $("#productModalTitle").textContent = "Edit product";
        bootstrap.Modal.getOrCreateInstance($("#productModal")).show();
      }
      if (remove && confirm("Delete this product?")) {
        try {
          await del(`/api/products/delete/${remove.dataset.productDelete}`);
          await loadProducts();
          alertBox("Product deleted.", "success");
        } catch (err) {
          alertBox(err.message);
        }
      }
    });
  }
  async function searchCustomer(phone) {
    const data = await get(
        `${API.customers}?phoneNumber=${encodeURIComponent(phone)}`,
    );
    const box = $("#customerResult");
    if (data?.exists === false) {
      box.innerHTML =
          '<div class="empty-state"><i class="bi bi-person-x"></i><p>No customer found for this phone number.</p></div>';
      return;
    }
    const c = data?.customer || data?.Customer || data?.customerDetails || data;
    box.innerHTML = `<div class="d-flex justify-content-between flex-wrap gap-3"><div><span class="eyebrow text-primary">CUSTOMER PROFILE</span><h2 class="h4 mt-2 mb-1">${esc(c.customerName || c.name || "Customer")}</h2><div class="text-secondary small">${esc(c.phoneNumber || phone)} · ${esc(c.email || "No email")}</div><div class="text-secondary small mt-1">${esc(c.address || "")}</div></div><div class="text-end"><div class="text-secondary small">Purchase count</div><div class="h3">${esc(c.purchaseCount ?? "—")}</div></div></div><hr><div class="d-flex align-items-center justify-content-between"><h3 class="h6 fw-semibold">Purchase history</h3><button class="btn btn-sm btn-outline-primary" id="customerHistoryBtn">Load history</button></div><div id="customerHistory" class="mt-2 text-secondary small">Select load history to view purchases.</div>`;
    $("#customerHistoryBtn")?.addEventListener("click", async () => {
      try {
        const history = await get(
            `${API.purchases}/phone-number/${encodeURIComponent(phone)}`,
        );
        $("#customerHistory").innerHTML = history.length
            ? `<div class="table-responsive"><table class="table"><thead><tr><th>Purchase</th><th>Total</th><th>Balance</th><th>Date</th></tr></thead><tbody>${history.map((x) => `<tr><td>#${esc(x.purchaseId)}</td><td>${money(x.price)}</td><td>${money(x.balance)}</td><td>${esc(formatDate(x.dte_created))}</td></tr>`).join("")}</tbody></table></div>`
            : "No purchase history.";
      } catch (err) {
        $("#customerHistory").textContent = err.message;
      }
    });
  }
  function itemRow(products) {
    const options = products
        .map(
            (p) =>
                `<option value="${p.productId}" data-price="${p.price}">${esc(p.productName)} · ${money(p.price)}</option>`,
        )
        .join("");
    const row = document.createElement("div");
    row.className = "purchase-item-row";
    row.innerHTML = `<div class="item-product"><label class="form-label">Product</label><select class="form-select item-product-select" required><option value="">Choose product</option>${options}</select></div><div><label class="form-label">Quantity</label><input class="form-control item-qty" type="number" min="1" step="1" value="1" required></div><div><label class="form-label">Unit price</label><input class="form-control item-price" type="number" min="0" step=".01" required></div><div><label class="form-label">Line total</label><input class="form-control item-total" readonly></div><button type="button" class="btn btn-light item-remove" title="Remove item"><i class="bi bi-x-lg"></i></button>`;
    const select = $(".item-product-select", row),
        qty = $(".item-qty", row),
        price = $(".item-price", row);
    select.addEventListener("change", () => {
      price.value = select.selectedOptions[0]?.dataset.price || "";
      recalcRow();
    });
    qty.addEventListener("input", recalcRow);
    price.addEventListener("input", recalcRow);
    function recalcRow() {
      $(".item-total", row).value = (
          (Number(qty.value) || 0) * (Number(price.value) || 0)
      ).toFixed(2);
      recalcPurchase();
    }
    $(".item-remove", row).addEventListener("click", () => {
      row.remove();
      recalcPurchase();
    });
    return row;
  }
  function recalcPurchase() {
    const total = $$("#purchaseItems .item-total").reduce(
        (s, e) => s + (Number(e.value) || 0),
        0,
    );
    if ($("#purchaseTotal")) $("#purchaseTotal").value = total.toFixed(2);
    const advance = Number($("#advancePaid")?.value) || 0;
    if ($("#purchaseBalance"))
      $("#purchaseBalance").value = Math.max(0, total - advance).toFixed(2);
    if ($("#paymentStatusDisplay"))
      $("#paymentStatusDisplay").value = getPaymentStatusFromBalance(total, advance);
  }
  async function initPurchaseCodeSelects() {
    await Promise.all([
      loadCodeOptions($("#paymentMethodSelect"), "PAYMENT_METHOD"),
      loadCodeOptions($("#orderStatusSelect"), "ORDER_STATUS"),
    ]);
    recalcPurchase();
  }
  async function loadCodeOptions(selectElement, codeType, selectedValue = "") {
    if (!selectElement) return;
    try {
      const values = await get(
          `/api/codes/getCodesByType/${encodeURIComponent(codeType)}`,
      );
      const opts = Array.isArray(values) ? values : [];
      selectElement.innerHTML =
          opts.length > 0
              ? `<option value="">Select</option>${opts
                  .map(
                      (item) =>
                          `<option value="${esc(item)}" ${selectedValue && String(item) === String(selectedValue) ? "selected" : ""}>${esc(item)}</option>`,
                  )
                  .join("")}`
              : '<option value="">No values</option>';
      if (selectedValue && opts.some((item) => String(item) === String(selectedValue))) {
        selectElement.value = selectedValue;
      }
    } catch (err) {
      selectElement.innerHTML = '<option value="">Unavailable</option>';
    }
  }
  async function loadPurchaseList(url = `${API.purchases}/getAllTasks`) {
    const rows = await get(url);
    renderPurchaseRows($("#purchasesTable"), Array.isArray(rows) ? rows : []);
  }
  function bindPurchases() {
    const form = $("#purchaseForm");
    if (!form) return;
    $("#purchaseCreatePanel").classList.add("d-none");
    $("#showPurchaseForm").addEventListener("click", () =>
        $("#purchaseCreatePanel").classList.remove("d-none"),
    );
    $("#hidePurchaseForm").addEventListener("click", () =>
        $("#purchaseCreatePanel").classList.add("d-none"),
    );
    $("#addPurchaseItem").addEventListener("click", () => {
      if (!window.productCache?.length) {
        alertBox("Add at least one active product before creating a purchase.");
        return;
      }
      $("#purchaseItems").appendChild(itemRow(window.productCache));
    });
    $("#advancePaid").addEventListener("input", recalcPurchase);
    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      if (!form.reportValidity()) return;
      const rows = $$("#purchaseItems .purchase-item-row");
      if (!rows.length) {
        alertBox("Add at least one purchase item.");
        return;
      }
      const items = rows.map((row) => ({
        product: { productId: Number($(".item-product-select", row).value) },
        quantity: Number($(".item-qty", row).value),
        itemPrice: Number($(".item-price", row).value),
        total: Number($(".item-total", row).value),
      }));
      const fd = new FormData(form);
      const total = Number($("#purchaseTotal").value),
          advance = Number(fd.get("advancePaid")) || 0;
      if (advance > total) {
        alertBox("Advance paid cannot exceed total price.");
        return;
      }
      const payload = {
        customerName: fd.get("customerName"),
        phoneNumber: fd.get("phoneNumber"),
        email: fd.get("email"),
        address: fd.get("address"),
        items,
        price: total,
        paymentMethod: fd.get("paymentMethod"),
        paymentStatus: getPaymentStatusFromBalance(total, advance),
        advancePaid: advance,
        balance: Math.max(0, total - advance),
        remarks: fd.get("remarks"),
      };
      try {
        const result = await post(`${API.purchases}/add`, payload);
        alertBox(
            `Purchase saved${result?.id ? ` · ID #${result.id}` : ""}.`,
            "success",
        );
        form.reset();
        $("#purchaseItems").innerHTML = "";
        await initPurchaseCodeSelects();
        recalcPurchase();
        await loadPurchaseList();
      } catch (err) {
        alertBox(err.message);
      }
    });

    $$(".purchase-filter").forEach((btn) =>
        btn.addEventListener("click", async () => {
          try {
            const url =
                btn.dataset.filter === "today"
                    ? `${API.purchases}/today`
                    : btn.dataset.filter === "month"
                        ? `${API.purchases}/month`
                        : `${API.purchases}/getAllTasks`;
            await loadPurchaseList(url);
          } catch (err) {
            alertBox(err.message);
          }
        }),
    );

    $("#purchaseSearchBtn").addEventListener("click", async () => {
      const q = $("#purchaseSearch").value.trim();
      if (!q) return;
      try {
        const isPhone = /^[+\d\s-]+$/.test(q);
        await loadPurchaseList(
            `${API.purchases}/${isPhone ? "phone-number" : "cust-name"}/${encodeURIComponent(q)}`,
        );
      } catch (err) {
        alertBox(err.message);
      }
    });

    $("#purchasesTable").addEventListener("click", (e) => {
      const btn = e.target.closest("[data-purchase-view]");
      if (btn) showPurchase(btn.dataset.purchaseView);
    });
  }
  async function showPurchase(id) {
    try {
      const p = await get(`${API.purchases}/${id}`);
      window.currentPurchaseId = id;
      const c = p.customer || {},
          items = p.items || [];
      $("#purchaseDetailBody").innerHTML =
          `<div class="detail-grid mb-3"><div class="detail-cell"><small>Purchase ID</small><strong>#${esc(p.purchaseId)}</strong></div><div class="detail-cell"><small>Total</small><strong>${money(p.price)}</strong></div><div class="detail-cell"><small>Balance</small><strong>${money(p.balance)}</strong></div><div class="detail-cell"><small>Customer</small><strong>${esc(c.customerName || "—")}</strong></div><div class="detail-cell"><small>Phone</small><strong>${esc(c.phoneNumber || "—")}</strong></div><div class="detail-cell"><small>Date</small><strong>${esc(formatDate(p.createdDate))}</strong></div></div><h3 class="h6 fw-semibold">Items</h3><div class="table-responsive"><table class="table"><thead><tr><th>Product</th><th>Qty</th><th>Price</th><th>Total</th></tr></thead><tbody>${items.map((i) => `<tr><td>${esc(i.product?.productName || "Product")}</td><td>${esc(i.quantity)}</td><td>${money(i.itemPrice)}</td><td>${money(i.total)}</td></tr>`).join("")}</tbody></table></div><div class="small text-secondary mt-3">Remarks: ${esc(p.remarks || "—")}</div><div class="mt-4"><h3 class="h6 fw-semibold mb-2">Notes</h3><div id="purchaseNotesList" class="list-group list-group-flush"></div></div>`;
      // await loadPurchaseNotes(id, "#purchaseNotesList");
      $("#purchaseDetailBody").dataset.purchaseId = String(id);
      bootstrap.Modal.getOrCreateInstance($("#purchaseDetailModal")).show();
    } catch (err) {
      alertBox(err.message);
    }
  }
  async function loadTasks() {
    const rows = await get(`${API.purchases}/pending-tasks`);
    $("#tasksTable").innerHTML = rows.length
        ? rows
            .map(
                (x) =>
                    `<tr><td>#${esc(x.purchaseId)}</td><td>${esc(x.customerName)}</td><td>${esc(x.phoneNumber)}</td><td>${money(x.price)}</td><td>${money(x.balance)}</td><td>${esc(x.remark || "—")}</td><td><button class="table-action" data-purchase-view="${esc(x.purchaseId)}">View</button></td></tr>`,
            )
            .join("")
        : `<tr><td colspan="7" class="text-center text-secondary py-4">No pending tasks.</td></tr>`;
  }
  async function loadIncome() {
    const [a, b, c] = await Promise.all([
      get(`${API.income}/today`),
      get(`${API.income}/weekly`),
      get(`${API.income}/monthly`),
    ]);
    $("#incomeToday").textContent = money(a);
    $("#incomeWeekly").textContent = money(b);
    $("#incomeMonthly").textContent = money(c);
  }
  function bindIncome() {
    $("#incomeRangeForm")?.addEventListener("submit", async (e) => {
      e.preventDefault();
      const fd = new FormData(e.currentTarget),
          start = fd.get("start"),
          end = fd.get("end");
      if (start > end) {
        alertBox("Start date must be before or equal to end date.");
        return;
      }
      try {
        const value = await get(
            `${API.income}/range?start=${encodeURIComponent(start)}&end=${encodeURIComponent(end)}`,
        );
        $("#rangeValue").textContent = money(value);
        $("#rangeResult").classList.remove("d-none");
      } catch (err) {
        alertBox(err.message);
      }
    });
  }
  function bindInvoice() {
    $("#invoiceForm")?.addEventListener("submit", async (e) => {
      e.preventDefault();
      const id = new FormData(e.currentTarget).get("purchaseId");
      try {
        const invoice = await post(
            `${API.invoice}/generate/${encodeURIComponent(id)}`,
            {},
        );
        $("#invoiceResult").innerHTML =
            `<div class="alert alert-success d-flex justify-content-between align-items-center flex-wrap gap-2"><span>Invoice ${esc(invoice.invoiceNumber || "generated")} created.</span><button class="btn btn-sm btn-primary" id="downloadInvoice">Download PDF</button></div>`;
        $("#downloadInvoice").addEventListener("click", () =>
            downloadInvoice(id),
        );
      } catch (err) {
        alertBox(err.message);
      }
    });
    $("#detailInvoiceBtn")?.addEventListener("click", () => {
      if (window.currentPurchaseId) downloadInvoice(window.currentPurchaseId);
    });
  }
  async function downloadInvoice(id) {
    try {
      const response = await fetch(`${API.invoice}/download/${id}`, {
        headers: token() ? { Authorization: `Bearer ${token()}` } : {},
      });
      if (!response.ok) throw new Error("Unable to download invoice.");
      const blob = await response.blob(),
          url = URL.createObjectURL(blob),
          a = document.createElement("a");
      a.href = url;
      a.download = `invoice-${id}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
    } catch (err) {
      alertBox(err.message);
    }
  }
  async function loadProfile() {
    const result = await get(API.profile),
        u = result.User || result.user || result;
    $("#profileSummary").textContent =
        `${u.firstName || ""} ${u.lastName || ""} · ${u.username || ""}`;
    $("#profileForm").email.value = u.email || "";
    $("#profileForm").phone.value = u.phone || "";
    $("#sidebarUsername").textContent =
        u.username || u.firstName || "Workspace user";
  }
  function bindProfile() {
    $("#profileForm")?.addEventListener("submit", async (e) => {
      e.preventDefault();
      const fd = new FormData(e.currentTarget);
      try {
        await put(API.profile, {
          email: fd.get("email"),
          phone: fd.get("phone"),
        });
        alertBox("Profile updated successfully.", "success");
      } catch (err) {
        alertBox(err.message);
      }
    });
    qty.addEventListener("input", recalc);
    price.addEventListener("input", recalc);
    $(".item-remove", row).addEventListener("click", () => {
      row.remove();
      recalcEditPurchase();
    });
    recalc();
    return row;
  }
  async function initApp() {
    if (!token()) {
      location.href = "/login";
      return;
    }
    const section = document.body.dataset.section || "dashboard";
    // const titles = {
    //   dashboard: "Overview",
    //   customers: "Customers",
    //   products: "Products",
    //   purchases: "Purchases",
    //   tasks: "Pending tasks",
    //   income: "Income reports",
    //   invoices: "Invoices",
    //   profile: "My profile",
    // };
    // $("#pageHeading").textContent = titles[section] || "Workspace";
    $(`[data-nav="${section}"]`)?.classList.add("active");
    $$(".page-section").forEach((el) =>
        el.classList.toggle("d-none", el.dataset.section !== section),
    );
    $("#todayLabel").textContent = new Date().toLocaleDateString("en-IN", {
      weekday: "short",
      day: "2-digit",
      month: "short",
      year: "numeric",
    });
    $("#sidebarToggle")?.addEventListener("click", () =>
        $("#sidebar").classList.toggle("open"),
    );
    $("#logoutButton")?.addEventListener("click", () => {
      localStorage.removeItem("deskflow_token");
      location.href = "/login";
    });
    $("#purchasesTable")?.addEventListener("click", (e) => {
      const b = e.target.closest("[data-purchase-view]");
      if (b) showPurchase(b.dataset.purchaseView);
    });
    try {
      if (section === "dashboard") await loadDashboard();
      if (section === "customers")
        $("#customerSearchForm").addEventListener("submit", async (e) => {
          e.preventDefault();
          try {
            await searchCustomer($("#customerPhone").value.trim());
          } catch (err) {
            alertBox(err.message);
          }
        });
      if (section === "products") {
        bindProductForm();
        await loadProducts();
      }
      if (section === "purchases") {
        bindPurchases();
        await loadProducts();
        await loadPurchaseList();
      }
      if (section === "tasks") {
        await loadTasks();
        $("#refreshTasks").addEventListener("click", loadTasks);
      }
      if (section === "income") {
        bindIncome();
        await loadIncome();
      }
      if (section === "invoices") bindInvoice();
      if (section === "profile") {
        bindProfile();
        await loadProfile();
      }
    } catch (err) {
      alertBox(err.message);
    }
  }
  document.addEventListener("DOMContentLoaded", () => {
    if (document.body.classList.contains("app-page")) initApp();
  });
  return { bindLogin, bindSignup };
})();

