const API = "/api/employees";

let employees = [];
let editId = null;

const form = document.getElementById("employeeForm");
const table = document.getElementById("employeeTable");

async function apiRequest(url, options = {}) {
    const response = await fetch(url, {
        credentials: "same-origin",
        headers: {
            "Content-Type": "application/json",
            ...options.headers
        },
        ...options
    });

    if (response.status === 401) {
        alert("Session expired. Please login again.");
        window.location.href = "/login.html";
        throw new Error("Not logged in");
    }

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(data.message || "Something went wrong");
    }

    return data;
}

async function loadEmployees() {
    try {
        employees = await apiRequest(API);
        displayEmployees();
        await loadStats();
    } catch (error) {
        showMessage(error.message, true);
    }
}

async function loadStats() {
    try {
        const stats = await apiRequest(`${API}/stats`);

        document.getElementById("totalEmployees").textContent =
            stats.totalEmployees;

        document.getElementById("activeEmployees").textContent =
            stats.activeEmployees;

        document.getElementById("inactiveEmployees").textContent =
            stats.inactiveEmployees;

    } catch (error) {
        console.error(error);
    }
}

function displayEmployees() {
    table.innerHTML = "";

    if (employees.length === 0) {
        table.innerHTML = `
            <tr>
                <td colspan="8">No employees found</td>
            </tr>
        `;
        return;
    }

    employees.forEach(emp => {
        const row = document.createElement("tr");

        const values = [
            emp.employeeName,
            emp.phone,
            emp.email,
            emp.role,
            emp.site,
            emp.joiningDate,
            formatSalary(emp.salary)
        ];

        values.forEach(value => {
            const cell = document.createElement("td");
            cell.textContent = value ?? "";
            row.appendChild(cell);
        });

        const statusCell = document.createElement("td");
        statusCell.textContent = emp.status;
        row.appendChild(statusCell);

        const actionCell = document.createElement("td");

        const editButton = document.createElement("button");
        editButton.textContent = "Edit";
        editButton.type = "button";
        editButton.onclick = () => editEmployee(emp.id);

        const deleteButton = document.createElement("button");
        deleteButton.textContent = "Delete";
        deleteButton.type = "button";
        deleteButton.onclick = () => deleteEmployee(emp.id);

        actionCell.append(editButton, deleteButton);
        row.appendChild(actionCell);

        table.appendChild(row);
    });
}

function formatSalary(value) {
    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 0
    }).format(Number(value || 0));
}

form.addEventListener("submit", async function (event) {
    event.preventDefault();

    const employeeData = {
        employeeName: document.getElementById("employeeName").value.trim(),
        phone: document.getElementById("phone").value.trim(),
        email: document.getElementById("email").value.trim(),
        role: document.getElementById("role").value,
        site: document.getElementById("site").value.trim(),
        joiningDate: document.getElementById("joiningDate").value,
        salary: Number(document.getElementById("salary").value),
        status: document.getElementById("status").value
    };

    if (!/^\d{10}$/.test(employeeData.phone)) {
        showMessage("Enter a valid 10-digit phone number", true);
        return;
    }

    if (!Number.isFinite(employeeData.salary) || employeeData.salary < 0) {
        showMessage("Enter a valid salary", true);
        return;
    }

    const saveButton = document.getElementById("saveButton");
    saveButton.disabled = true;

    try {
        if (editId === null) {
            await apiRequest(API, {
                method: "POST",
                body: JSON.stringify(employeeData)
            });

            showMessage("Employee saved successfully");
        } else {
            await apiRequest(`${API}/${editId}`, {
                method: "PUT",
                body: JSON.stringify(employeeData)
            });

            showMessage("Employee updated successfully");
        }

        resetForm();
        await loadEmployees();

    } catch (error) {
        showMessage(error.message, true);
    } finally {
        saveButton.disabled = false;
    }
});

function editEmployee(id) {
    const emp = employees.find(item => item.id === id);

    if (!emp) return;

    editId = id;

    document.getElementById("employeeName").value = emp.employeeName;
    document.getElementById("phone").value = emp.phone;
    document.getElementById("email").value = emp.email;
    document.getElementById("role").value = emp.role;
    document.getElementById("site").value = emp.site;
    document.getElementById("joiningDate").value = emp.joiningDate;
    document.getElementById("salary").value = emp.salary;
    document.getElementById("status").value = emp.status;

    document.getElementById("formTitle").textContent = "Edit Employee";
    document.getElementById("saveButton").textContent = "Update Employee";

    form.scrollIntoView({ behavior: "smooth" });
}

async function deleteEmployee(id) {
    if (!confirm("Are you sure you want to delete this employee?")) {
        return;
    }

    try {
        await apiRequest(`${API}/${id}`, {
            method: "DELETE"
        });

        showMessage("Employee deleted successfully");
        await loadEmployees();

    } catch (error) {
        showMessage(error.message, true);
    }
}

function resetForm() {
    form.reset();
    editId = null;

    document.getElementById("formTitle").textContent = "Add Employee";
    document.getElementById("saveButton").textContent = "Save Employee";
}

document.getElementById("cancelButton").addEventListener("click", resetForm);

function showMessage(message, isError = false) {
    const messageElement = document.getElementById("message");

    messageElement.textContent = message;
    messageElement.style.color = isError ? "red" : "green";
}

loadEmployees();