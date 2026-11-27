document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("expenseForm");
    const table = document.getElementById("expenseTable");

    const API = "/api/expenses";

    let expenses = [];

    // LOCAL DATE
    function getToday() {
        const now = new Date();
        const year = now.getFullYear();
        const month = String(now.getMonth() + 1).padStart(2, "0");
        const day = String(now.getDate()).padStart(2, "0");

        return `${year}-${month}-${day}`;
    }

    document.getElementById("expenseDate").value = getToday();

    // FORMAT MONEY
    function formatMoney(value) {
        return "₹" + Number(value).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    }

    // LOAD EXPENSES FROM DATABASE
    async function loadExpenses() {

        try {
            const response = await fetch(API);

            if (response.status === 401) {
                window.location.href = "login.html";
                return;
            }

            if (!response.ok) {
                throw new Error("Unable to load expenses");
            }

            expenses = await response.json();

            displayExpenses();

        } catch (error) {
            console.error(error);

            table.innerHTML = `
                <tr>
                    <td colspan="7" style="text-align:center">
                        Unable to load expenses
                    </td>
                </tr>`;
        }
    }

    // ADD EXPENSE
    form.addEventListener("submit", async (event) => {

        event.preventDefault();

        const expense = {
            expenseDate: document.getElementById("expenseDate").value,
            siteName: document.getElementById("siteName").value.trim(),
            category: document.getElementById("category").value,
            description: document.getElementById("description").value.trim(),
            amount: Number(document.getElementById("amount").value),
            paymentMethod: document.getElementById("paymentMethod").value,
            notes: document.getElementById("notes").value.trim()
        };

        if (!expense.expenseDate ||
            !expense.siteName ||
            !expense.category ||
            !expense.description ||
            !expense.paymentMethod ||
            !Number.isFinite(expense.amount) ||
            expense.amount <= 0) {

            alert("Please enter valid expense details.");
            return;
        }

        const submitButton = form.querySelector(
            'button[type="submit"]'
        );

        try {

            submitButton.disabled = true;
            submitButton.textContent = "Saving...";

            const response = await fetch(API, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(expense)
            });

            if (response.status === 401) {
                window.location.href = "login.html";
                return;
            }

            if (!response.ok) {
                const message = await response.text();
                throw new Error(message || "Expense save failed");
            }

            alert("Expense saved successfully!");

            form.reset();
            document.getElementById("expenseDate").value = getToday();

            await loadExpenses();

        } catch (error) {
            console.error(error);
            alert(error.message);

        } finally {
            submitButton.disabled = false;
            submitButton.textContent = "Save Expense";
        }
    });

    // DISPLAY EXPENSES
    function displayExpenses() {

        table.innerHTML = "";

        if (expenses.length === 0) {
            table.innerHTML = `
                <tr>
                    <td colspan="7" style="text-align:center">
                        No expenses added yet
                    </td>
                </tr>`;
        }

        expenses.forEach(item => {

            const row = document.createElement("tr");

            const values = [
                item.expenseDate,
                item.siteName,
                item.category,
                item.description,
                formatMoney(item.amount),
                item.paymentMethod
            ];

            values.forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value ?? "-";
                row.appendChild(cell);
            });

            const actionCell = document.createElement("td");
            const deleteButton = document.createElement("button");

            deleteButton.className = "delete-btn";
            deleteButton.textContent = "Delete";

            deleteButton.addEventListener("click", () => {
                deleteExpense(item.id);
            });

            actionCell.appendChild(deleteButton);
            row.appendChild(actionCell);

            table.appendChild(row);
        });

        updateSummary();
    }

    // CATEGORY TOTAL
    function getCategoryTotal(category) {

        return expenses
            .filter(item => item.category === category)
            .reduce((sum, item) => sum + Number(item.amount), 0);
    }

    // UPDATE STATISTICS FROM REAL DATABASE DATA
    function updateSummary() {

        const labour = getCategoryTotal("Labour");
        const material = getCategoryTotal("Material");
        const equipment = getCategoryTotal("Equipment");
        const transport = getCategoryTotal("Transport");
        const other = getCategoryTotal("Other");

        const total = expenses.reduce(
            (sum, item) => sum + Number(item.amount), 0
        );

        document.getElementById("totalExpenses").textContent =
            formatMoney(total);

        document.getElementById("labourExpenses").textContent =
            formatMoney(labour);

        document.getElementById("materialExpenses").textContent =
            formatMoney(material);

        document.getElementById("otherExpenses").textContent =
            formatMoney(equipment + transport + other);

        document.getElementById("labourCategory").textContent =
            formatMoney(labour);

        document.getElementById("materialCategory").textContent =
            formatMoney(material);

        document.getElementById("equipmentCategory").textContent =
            formatMoney(equipment);

        document.getElementById("transportCategory").textContent =
            formatMoney(transport);

        document.getElementById("otherCategory").textContent =
            formatMoney(other);
    }

    // DELETE EXPENSE
    async function deleteExpense(id) {

        if (!confirm("Are you sure you want to delete this expense?")) {
            return;
        }

        try {

            const response = await fetch(`${API}/${id}`, {
                method: "DELETE"
            });

            if (response.status === 401) {
                window.location.href = "login.html";
                return;
            }

            if (!response.ok) {
                throw new Error("Expense deletion failed");
            }

            alert("Expense deleted successfully!");

            await loadExpenses();

        } catch (error) {
            console.error(error);
            alert(error.message);
        }
    }

    // INITIAL DATABASE LOAD
    loadExpenses();

});