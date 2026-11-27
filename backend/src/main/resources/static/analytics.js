document.addEventListener("DOMContentLoaded", function () {
    loadAnalytics();
});

const API = "/api/analytics";

// Currency format
function money(value) {
    return "₹" + Number(value || 0).toLocaleString("en-IN", {
        maximumFractionDigits: 2
    });
}

// Safe text display
function safe(value) {
    const element = document.createElement("span");
    element.textContent = value ?? "";
    return element.innerHTML;
}

// Load analytics from backend
async function loadAnalytics() {

    const message = document.getElementById("pageMessage");

    message.textContent = "";
    message.className = "message";

    try {

        const response = await fetch(API, {
            method: "GET",
            credentials: "same-origin",
            headers: {
                "Accept": "application/json"
            }
        });

        if (response.status === 401 || response.status === 403) {
            throw new Error("Please login to view analytics.");
        }

        if (!response.ok) {
            throw new Error("Unable to load analytics data.");
        }

        const data = await response.json();

        // Summary cards
        document.getElementById("projects").textContent =
            data.totalProjects ?? 0;

        document.getElementById("progress").textContent =
            (data.averageProgress ?? 0) + "%";

        document.getElementById("expenses").textContent =
            money(data.totalExpenses);

        document.getElementById("employees").textContent =
            data.totalEmployees ?? 0;

        // Expense breakdown
        showExpenses(data.expenseBreakdown || {});

        // Project progress
        showProgress(data.projects || []);

        // Project performance table
        showProjects(data.projects || []);

    } catch (error) {

        console.error("Analytics Error:", error);

        message.textContent = error.message;
        message.className = "message error";

        document.getElementById("projects").textContent = "--";
        document.getElementById("progress").textContent = "--";
        document.getElementById("expenses").textContent = "--";
        document.getElementById("employees").textContent = "--";

        document.getElementById("expenseBreakdown").innerHTML =
            '<p class="message">Analytics data unavailable.</p>';

        document.getElementById("projectProgress").innerHTML =
            '<p class="message">Analytics data unavailable.</p>';

        document.getElementById("projectTable").innerHTML =
            '<tr><td colspan="5" class="message">Unable to load projects.</td></tr>';
    }
}

// Expense breakdown
function showExpenses(breakdown) {

    const container = document.getElementById("expenseBreakdown");

    const entries = Object.entries(breakdown);

    if (entries.length === 0) {
        container.innerHTML =
            '<p class="message">No expense records available yet.</p>';
        return;
    }

    const total = entries.reduce(
        (sum, item) => sum + Number(item[1] || 0), 0
    );

    container.innerHTML = entries.map(([category, amount]) => {

        const percentage = total > 0
            ? (Number(amount) / total) * 100
            : 0;

        return `
            <div class="bar-row">

                <div class="bar-info">
                    <span>${safe(category)}</span>
                    <b>${money(amount)}</b>
                </div>

                <div class="bar-bg">
                    <div class="bar"
                         style="width:${percentage}%">
                    </div>
                </div>

            </div>
        `;

    }).join("");
}

// Project progress
function showProgress(projects) {

    const container = document.getElementById("projectProgress");

    if (projects.length === 0) {
        container.innerHTML =
            '<p class="message">No projects available yet.</p>';
        return;
    }

    container.innerHTML = projects.map(project => {

        const progress = Math.min(
            100,
            Math.max(0, Number(project.progress || 0))
        );

        return `
            <div class="progress-item">

                <div class="progress-info">
                    <span>${safe(project.projectName)}</span>
                    <b>${progress}%</b>
                </div>

                <div class="progress-bg">
                    <div class="progress-fill"
                         style="width:${progress}%">
                    </div>
                </div>

            </div>
        `;

    }).join("");
}

// Project performance table
function showProjects(projects) {

    const table = document.getElementById("projectTable");

    if (projects.length === 0) {

        table.innerHTML = `
            <tr>
                <td colspan="5" class="message">
                    No projects created yet.
                </td>
            </tr>
        `;

        return;
    }

    table.innerHTML = projects.map(project => {

        return `
            <tr>
                <td>${safe(project.projectName)}</td>

                <td>${safe(project.location)}</td>

                <td>${Number(project.progress || 0)}%</td>

                <td>${money(project.budget)}</td>

                <td>${money(project.spent)}</td>
            </tr>
        `;

    }).join("");
}