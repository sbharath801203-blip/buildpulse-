let sites = [];
let editId = null;

const form = document.getElementById("siteForm");
const message = document.getElementById("message");

function showMessage(text, color = "green") {
    message.textContent = text;
    message.style.color = color;
}

async function loadSites() {
    try {
        const response = await fetch("/api/sites");

        if (response.status === 401) {
            showMessage("Please login again!", "red");
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load sites");
        }

        sites = await response.json();
        displaySites();
        await loadStats();

    } catch (error) {
        console.error(error);
        showMessage("Failed to load sites", "red");
    }
}

async function loadStats() {
    try {
        const response = await fetch("/api/sites/stats");

        if (!response.ok) {
            throw new Error("Unable to load statistics");
        }

        const stats = await response.json();

        document.getElementById("totalSites").textContent =
            stats.totalSites;

        document.getElementById("activeSites").textContent =
            stats.activeSites;

        document.getElementById("completedSites").textContent =
            stats.completedSites;

    } catch (error) {
        console.error(error);
    }
}

function displaySites() {
    const table = document.getElementById("siteTable");
    table.innerHTML = "";

    if (sites.length === 0) {
        table.innerHTML =
            '<tr><td colspan="8">No sites added yet.</td></tr>';
        return;
    }

    sites.forEach(site => {
        const row = document.createElement("tr");

        const values = [
            site.id,
            site.siteName,
            site.location,
            site.manager,
            site.startDate,
            site.status,
            site.progress + "%"
        ];

        values.forEach(value => {
            const cell = document.createElement("td");
            cell.textContent = value ?? "";
            row.appendChild(cell);
        });

        const actionCell = document.createElement("td");

        const editButton = document.createElement("button");
        editButton.textContent = "Edit";
        editButton.type = "button";
        editButton.addEventListener("click", () => editSite(site.id));

        const deleteButton = document.createElement("button");
        deleteButton.textContent = "Delete";
        deleteButton.type = "button";
        deleteButton.addEventListener("click", () => deleteSite(site.id));

        actionCell.appendChild(editButton);
        actionCell.appendChild(deleteButton);
        row.appendChild(actionCell);

        table.appendChild(row);
    });
}

form.addEventListener("submit", async function(event) {
    event.preventDefault();

    const siteData = {
        siteName: document.getElementById("siteName").value.trim(),
        location: document.getElementById("location").value.trim(),
        manager: document.getElementById("manager").value.trim(),
        startDate: document.getElementById("startDate").value,
        status: document.getElementById("status").value,
        progress: Number(document.getElementById("progress").value)
    };

    if (
        !siteData.siteName ||
        !siteData.location ||
        !siteData.manager ||
        !siteData.startDate ||
        !siteData.status ||
        !Number.isInteger(siteData.progress) ||
        siteData.progress < 0 ||
        siteData.progress > 100
    ) {
        showMessage("Please enter valid site details", "red");
        return;
    }

    const url = editId === null
        ? "/api/sites"
        : `/api/sites/${editId}`;

    const method = editId === null ? "POST" : "PUT";

    try {
        const response = await fetch(url, {
            method: method,
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(siteData)
        });

        const result = await response.json();

        if (!response.ok) {
            showMessage(result.message || "Operation failed", "red");
            return;
        }

        showMessage(result.message || "Site saved successfully", "green");

        resetForm();
        await loadSites();

    } catch (error) {
        console.error(error);
        showMessage("Server connection failed", "red");
    }
});

function editSite(id) {
    const selectedSite = sites.find(site => site.id === id);

    if (!selectedSite) {
        showMessage("Site not found", "red");
        return;
    }

    editId = id;

    document.getElementById("siteName").value =
        selectedSite.siteName;

    document.getElementById("location").value =
        selectedSite.location;

    document.getElementById("manager").value =
        selectedSite.manager;

    document.getElementById("startDate").value =
        selectedSite.startDate;

    document.getElementById("status").value =
        selectedSite.status;

    document.getElementById("progress").value =
        selectedSite.progress;

    document.getElementById("saveButton").textContent = "Update Site";
    document.getElementById("cancelButton").style.display = "inline-block";

    showMessage("Edit site details and click Update Site", "blue");
}

async function deleteSite(id) {
    if (!confirm("Are you sure you want to delete this site?")) {
        return;
    }

    try {
        const response = await fetch(`/api/sites/${id}`, {
            method: "DELETE"
        });

        const result = await response.json();

        if (!response.ok) {
            showMessage(result.message || "Delete failed", "red");
            return;
        }

        showMessage(result.message, "green");
        await loadSites();

    } catch (error) {
        console.error(error);
        showMessage("Server connection failed", "red");
    }
}

function resetForm() {
    form.reset();
    editId = null;

    document.getElementById("progress").value = 0;
    document.getElementById("saveButton").textContent = "Add Site";
    document.getElementById("cancelButton").style.display = "none";
}

document.getElementById("cancelButton")
    .addEventListener("click", resetForm);

const ownerName =
    sessionStorage.getItem("ownerName") ||
    localStorage.getItem("ownerName");

if (ownerName) {
    document.getElementById("welcomeUser").textContent =
        "Welcome, " + ownerName;
}

loadSites();