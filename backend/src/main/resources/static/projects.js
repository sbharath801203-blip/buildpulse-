const API_URL = "/api/projects";
const MAX_PROJECTS = 4;

let projects = [];

const form = document.getElementById("projectForm");
const saveButton = document.getElementById("saveButton");

// Display messages
function showMessage(message, color = "red") {
    const element = document.getElementById("message");
    element.textContent = message;
    element.style.color = color;
}

// Load projects from database
async function loadProjects() {
    const table = document.getElementById("projectTable");

    table.innerHTML =
        "<tr><td colspan='6'>Loading projects...</td></tr>";

    try {
        const response = await fetch(API_URL);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Unable to load projects");
        }

        projects = result;
        showProjects();

    } catch (error) {
        console.error("Load error:", error);

        table.innerHTML =
            "<tr><td colspan='6'>Unable to load projects: " +
            error.message + "</td></tr>";

        showMessage(error.message);
    }
}

// Display projects
function showProjects() {
    const table = document.getElementById("projectTable");

    document.getElementById("projectCount").textContent =
        projects.length + " / " + MAX_PROJECTS;

    table.innerHTML = "";

    if (projects.length === 0) {
        table.innerHTML =
            "<tr><td colspan='6'>No projects found.</td></tr>";
        return;
    }

    projects.forEach(project => {
        const row = document.createElement("tr");

        const values = [
            project.id,
            project.projectName,
            project.location,
            project.startDate,
            project.status
        ];

        values.forEach(value => {
            const cell = document.createElement("td");
            cell.textContent = value ?? "";
            row.appendChild(cell);
        });

        const actionCell = document.createElement("td");
        actionCell.textContent = "—";
        row.appendChild(actionCell);

        table.appendChild(row);
    });
}

// Save new project
form.addEventListener("submit", async function(event) {
    event.preventDefault();

    const projectData = {
        projectName: document.getElementById("projectName").value.trim(),
        location: document.getElementById("location").value.trim(),
        startDate: document.getElementById("startDate").value,
        status: document.getElementById("status").value
    };

    if (!projectData.projectName ||
        !projectData.location ||
        !projectData.startDate) {
        showMessage("Please fill all project details.");
        return;
    }

    if (projects.length >= MAX_PROJECTS) {
        showMessage("Maximum 4 projects allowed!");
        return;
    }

    saveButton.disabled = true;

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(projectData)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Project save failed");
        }

        form.reset();

        await loadProjects();

        showMessage("Project saved successfully!", "green");

    } catch (error) {
        console.error("Save error:", error);
        showMessage(error.message);
    } finally {
        saveButton.disabled = false;
    }
});

// Load owner name
const ownerName =
    sessionStorage.getItem("ownerName") ||
    localStorage.getItem("ownerName");

if (ownerName) {
    document.getElementById("welcomeUser").textContent =
        "Welcome, " + ownerName;
}

// Start
loadProjects();