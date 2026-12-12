const currencyFormatter = new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
});

const weightFormatter = new Intl.NumberFormat("en-IN", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
});

let requestInProgress = false;
let hasCompletedInitialFetch = false;

function setText(id, value) {
    document.getElementById(id).textContent = value;
}

function addCell(row, value) {
    const cell = document.createElement("td");
    cell.textContent = value;
    row.appendChild(cell);
}

function addEmptyRow(body, columnCount, message) {
    const row = document.createElement("tr");
    const cell = document.createElement("td");
    cell.colSpan = columnCount;
    cell.textContent = message;
    row.appendChild(cell);
    body.replaceChildren(row);
}

function renderCategories(categories) {
    const body = document.getElementById("category-summary-body");
    body.replaceChildren();

    if (categories.length === 0) {
        addEmptyRow(body, 3, "No category data available.");
        return;
    }

    categories.forEach((category) => {
        const row = document.createElement("tr");
        addCell(row, category.category);
        addCell(row, `${weightFormatter.format(category.weight)} kg`);
        addCell(row, currencyFormatter.format(category.estimatedValue));
        body.appendChild(row);
    });
}

function renderUsers(users) {
    const body = document.getElementById("user-summary-body");
    body.replaceChildren();

    if (users.length === 0) {
        addEmptyRow(body, 4, "No registered users.");
        return;
    }

    users.forEach((user) => {
        const row = document.createElement("tr");
        addCell(row, user.userName);
        addCell(row, String(user.totalWasteMaterials));
        addCell(row, `${weightFormatter.format(user.totalWasteWeight)} kg`);
        addCell(row, currencyFormatter.format(user.totalEstimatedValue));
        body.appendChild(row);
    });
}

function renderRecentRecords(records) {
    const body = document.getElementById("recent-records-body");
    body.replaceChildren();

    if (records.length === 0) {
        addEmptyRow(body, 7, "No waste records yet.");
        return;
    }

    records.forEach((record) => {
        const row = document.createElement("tr");
        addCell(row, record.userName);
        addCell(row, String(record.materialId));
        addCell(row, record.materialName);
        addCell(row, record.category);
        addCell(row, `${weightFormatter.format(record.weight)} kg`);
        addCell(row, currencyFormatter.format(record.pricePerKg));
        addCell(row, currencyFormatter.format(record.estimatedValue));
        body.appendChild(row);
    });
}

function renderDashboard(data) {
    setText("total-users", String(data.totalUsers));
    setText("total-waste-weight", `${weightFormatter.format(data.totalWasteWeight)} kg`);
    setText("total-estimated-value", currencyFormatter.format(data.totalEstimatedValue));
    setText("total-waste-materials", String(data.totalWasteMaterials));

    renderCategories(data.categories);
    renderUsers(data.users);
    renderRecentRecords(data.recentWasteRecords);
    setText("last-updated", `Updated ${new Date().toLocaleTimeString()}`);
}

async function refreshDashboard() {
    if (requestInProgress) {
        return;
    }

    requestInProgress = true;
    const loadingMessage = document.getElementById("loading-message");
    const errorMessage = document.getElementById("error-message");
    loadingMessage.hidden = false;
    loadingMessage.textContent = hasCompletedInitialFetch
        ? "Refreshing dashboard data..."
        : "Loading dashboard data...";

    try {
        const response = await fetch("/api/dashboard", { cache: "no-store" });
        if (!response.ok) {
            throw new Error(`Server returned HTTP ${response.status}`);
        }

        const data = await response.json();
        renderDashboard(data);
        errorMessage.hidden = true;
    } catch (error) {
        errorMessage.textContent =
            `Dashboard data is unavailable. Check that the Java server is running. (${error.message})`;
        errorMessage.hidden = false;
    } finally {
        loadingMessage.hidden = true;
        requestInProgress = false;
        hasCompletedInitialFetch = true;
    }
}

refreshDashboard();
window.setInterval(refreshDashboard, 3000);
