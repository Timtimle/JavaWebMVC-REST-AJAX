"use strict";
const el = id => document.getElementById(id);
const state = { section: "categories", page: 0, size: 5, keyword: "", categoryId: "", totalPages: 1, editingId: null, rows: [], categories: [] };
const title = { categories: "danh mục", products: "sản phẩm" };

function notify(message, error = false) {
    const toast = el("toast");
    toast.textContent = message;
    toast.classList.toggle("error", error);
    toast.classList.remove("hidden");
    window.clearTimeout(notify.timeout);
    notify.timeout = window.setTimeout(() => toast.classList.add("hidden"), 3500);
}

async function api(path, options = {}) {
    const response = await fetch(path, {
        ...options,
        headers: { "Content-Type": "application/json", ...(options.headers || {}) }
    });
    if (!response.ok) {
        const problem = await response.json().catch(() => ({}));
        throw new Error(problem.error || `HTTP ${response.status}`);
    }
    return response.status === 204 ? null : response.json();
}

function cell(row, text, className = "") {
    const td = document.createElement("td");
    td.textContent = String(text ?? "");
    if (className) td.className = className;
    row.append(td);
    return td;
}

function actionButton(text, css, handler) {
    const button = document.createElement("button");
    button.textContent = text;
    button.className = `btn small ${css}`;
    button.type = "button";
    button.addEventListener("click", handler);
    return button;
}

async function loadCategoryOptions() {
    const categories = await api("/api/categories?size=100");
    state.categories = categories.content;
    const options = [el("fieldCategory"), el("filterCategory")];
    for (const select of options) {
        const selected = select.value;
        select.replaceChildren();
        if (select.id === "filterCategory") select.add(new Option("Tất cả danh mục", ""));
        for (const category of state.categories) select.add(new Option(category.name, category.id));
        select.value = selected;
    }
    if (!el("fieldCategory").value && state.categories.length) {
        el("fieldCategory").value = String(state.categories[0].id);
    }
}

async function refreshTotals() {
    const [c, p] = await Promise.all([api("/api/categories?size=1"), api("/api/products?size=1")]);
    el("countCategories").textContent = c.totalElements;
    el("countProducts").textContent = p.totalElements;
}

async function refresh() {
    try {
        const params = new URLSearchParams({ q: state.keyword, page: state.page, size: state.size });
        if (state.section === "products" && state.categoryId) params.set("categoryId", state.categoryId);
        const result = await api(`/api/${state.section}?${params}`);
        state.rows = result.content;
        state.totalPages = result.totalPages;
        const productMode = state.section === "products";
        el("tableHead").replaceChildren();
        const head = document.createElement("tr");
        for (const text of productMode ? ["ID", "Ảnh", "Sản phẩm", "Giá", "SL", "Danh mục", "Thao tác"] : ["ID", "Ảnh", "Danh mục", "Mô tả", "Thao tác"]) {
            const th = document.createElement("th");
            th.textContent = text;
            head.append(th);
        }
        el("tableHead").append(head);
        el("tableBody").replaceChildren();
        if (!state.rows.length) {
            const row = document.createElement("tr");
            const empty = cell(row, "Không có dữ liệu phù hợp.", "empty");
            empty.colSpan = productMode ? 7 : 5;
            el("tableBody").append(row);
        }
        for (const item of state.rows) {
            const row = document.createElement("tr");
            cell(row, item.id);
            const thumb = document.createElement("td");
            const imageUrl = productMode ? item.image : item.icon;
            if (imageUrl) {
                const image = document.createElement("img");
                image.src = imageUrl;
                image.alt = "Ảnh minh họa";
                image.loading = "lazy";
                image.style.cssText = "width:44px;height:44px;object-fit:cover;border-radius:7px";
                thumb.append(image);
            } else {
                thumb.textContent = "—";
            }
            row.append(thumb);
            cell(row, item.name);
            if (productMode) {
                cell(row, Number(item.price).toLocaleString("vi-VN") + " ₫");
                cell(row, item.quantity);
                cell(row, item.categoryName);
            } else {
                cell(row, item.description || "—", "muted");
            }
            const actions = document.createElement("div");
            actions.className = "actions";
            actions.append(actionButton("Sửa", "", () => showForm(item)));
            actions.append(actionButton("Xóa", "danger", () => remove(item)));
            const td = document.createElement("td");
            td.append(actions);
            row.append(td);
            el("tableBody").append(row);
        }
        el("recordInfo").textContent = `${result.totalElements} ${title[state.section]}`;
        el("pageInfo").textContent = `${result.totalPages ? result.number + 1 : 0} / ${result.totalPages}`;
        el("previousPage").disabled = result.first;
        el("nextPage").disabled = result.last;
    } catch (error) {
        notify(error.message, true);
    }
}

async function switchTab(section) {
    state.section = section;
    state.page = 0;
    state.keyword = "";
    state.categoryId = "";
    el("searchInput").value = "";
    el("filterCategory").value = "";
    el("filterCategory").classList.toggle("hidden", section !== "products");
    document.querySelectorAll(".tab").forEach(tab => tab.classList.toggle("active", tab.dataset.tab === section));
    await refresh();
}

function showForm(data = null) {
    const productMode = state.section === "products";
    if (productMode && !state.categories.length) {
        notify("Cần tạo danh mục trước khi thêm sản phẩm", true);
        return;
    }
    state.editingId = data ? data.id : null;
    el("editForm").reset();
    el("dialogTitle").textContent = `${data ? "Sửa" : "Thêm"} ${title[state.section]}`;
    el("productFields").classList.toggle("hidden", !productMode);
    el("fieldPrice").required = productMode;
    el("fieldQuantity").required = productMode;
    el("fieldCategory").required = productMode;
    el("fieldName").value = data?.name || "";
    el("fieldDescription").value = data?.description || "";
    if (productMode) {
        el("fieldPrice").value = data?.price ?? "";
        el("fieldQuantity").value = data?.quantity ?? "";
        el("fieldCategory").value = String(data?.categoryId ?? state.categories[0].id);
    }
    el("editDialog").showModal();
}

async function saveForm(event) {
    event.preventDefault();
    const data = {
        name: el("fieldName").value.trim(),
        description: el("fieldDescription").value.trim()
    };
    if (state.section === "products") {
        data.price = Number(el("fieldPrice").value);
        data.quantity = Number(el("fieldQuantity").value);
        data.categoryId = Number(el("fieldCategory").value);
    }
    try {
        const path = `/api/${state.section}${state.editingId ? `/${state.editingId}` : ""}`;
        const saved = await api(path, { method: state.editingId ? "PUT" : "POST", body: JSON.stringify(data) });
        const image = el("fieldFile").files[0];
        if (image) {
            const form = new FormData();
            form.append("file", image);
            const field = state.section === "categories" ? "icon" : "image";
            const response = await fetch(`/api/${state.section}/${saved.id}/${field}`, { method: "POST", body: form });
            if (!response.ok) {
                const details = await response.json().catch(() => ({}));
                throw new Error(details.error || "Upload ảnh thất bại");
            }
        }
        el("editDialog").close();
        notify("Đã lưu dữ liệu thành công.");
        await loadCategoryOptions();
        await refreshTotals();
        await refresh();
    } catch (error) {
        notify(error.message, true);
    }
}

async function remove(item) {
    if (!confirm(`Xóa ${title[state.section]} "${item.name}"?`)) return;
    try {
        await api(`/api/${state.section}/${item.id}`, { method: "DELETE" });
        notify("Đã xóa thành công.");
        await loadCategoryOptions();
        await refreshTotals();
        await refresh();
    } catch (error) {
        notify(error.message, true);
    }
}

async function main() {
    document.querySelectorAll(".tab").forEach(tab => tab.addEventListener("click", () => switchTab(tab.dataset.tab)));
    el("addButton").addEventListener("click", () => showForm());
    el("cancelDialog").addEventListener("click", () => el("editDialog").close());
    el("editForm").addEventListener("submit", saveForm);
    el("searchButton").addEventListener("click", () => { state.page = 0; state.keyword = el("searchInput").value; refresh(); });
    el("searchInput").addEventListener("keydown", e => { if (e.key === "Enter") el("searchButton").click(); });
    el("filterCategory").addEventListener("change", () => { state.page = 0; state.categoryId = el("filterCategory").value; refresh(); });
    el("pageSize").addEventListener("change", () => { state.page = 0; state.size = Number(el("pageSize").value); refresh(); });
    el("previousPage").addEventListener("click", () => { if (state.page > 0) { state.page--; refresh(); } });
    el("nextPage").addEventListener("click", () => { if (state.page < state.totalPages - 1) { state.page++; refresh(); } });
    try { await loadCategoryOptions(); await refreshTotals(); await refresh(); } catch (err) { notify(err.message, true); }
}
document.addEventListener("DOMContentLoaded", main);
