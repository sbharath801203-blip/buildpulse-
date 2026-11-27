document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("materialForm");
    const table = document.getElementById("materialTable");

    const totalMaterials = document.getElementById("totalMaterials");
    const totalStock = document.getElementById("totalStock");
    const usedStock = document.getElementById("usedStock");
    const lowStock = document.getElementById("lowStock");

    const API = "/api/materials";

    let materials = [];

    // LOAD MATERIALS FROM DATABASE
    async function loadMaterials() {
        try {
            const response = await fetch(API);

            if (response.status === 401) {
                window.location.href = "login.html";
                return;
            }

            if (!response.ok) {
                throw new Error("Unable to load materials");
            }

            materials = await response.json();

            displayMaterials();

        } catch (error) {
            console.error(error);
            table.innerHTML =
                '<tr><td colspan="9">Unable to load materials.</td></tr>';
        }
    }

    // ADD MATERIAL
    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const quantity = Number(
            document.getElementById("quantity").value
        );

        const used = Number(
            document.getElementById("used").value
        );

        const cost = Number(
            document.getElementById("cost").value
        );

        const alertLevel = Number(
            document.getElementById("alertLevel").value
        );

        if (quantity <= 0 || used < 0 || used > quantity ||
            cost < 0 || alertLevel < 0) {
            alert("Please enter valid material details.");
            return;
        }

        const material = {
            name: document.getElementById("materialName").value.trim(),
            site: document.getElementById("siteName").value.trim(),
            category: document.getElementById("category").value,
            quantity: quantity,
            used: used,
            unit: document.getElementById("unit").value,
            cost: cost,
            alertLevel: alertLevel
        };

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
                body: JSON.stringify(material)
            });

            if (response.status === 401) {
                window.location.href = "login.html";
                return;
            }

            if (!response.ok) {
                const errorMessage = await response.text();
                throw new Error(errorMessage || "Material save failed");
            }

            alert("Material saved successfully!");

            form.reset();
            await loadMaterials();

        } catch (error) {
            alert(error.message);
            console.error(error);

        } finally {
            submitButton.disabled = false;
            submitButton.textContent = "Save Material";
        }
    });

    // DISPLAY MATERIALS
    function displayMaterials() {

        table.innerHTML = "";

        if (materials.length === 0) {
            table.innerHTML = `
                <tr>
                    <td colspan="9" style="text-align:center">
                        No materials added yet
                    </td>
                </tr>`;
        }

        materials.forEach(item => {

            const remaining = Number(item.remaining);
            const quantity = Number(item.quantity);
            const used = Number(item.used);
            const cost = Number(item.cost);

            const isLow = remaining <= Number(item.alertLevel);

            const row = document.createElement("tr");

            const values = [
                item.name,
                item.site,
                item.category,
                `${quantity} ${item.unit}`,
                `${used} ${item.unit}`,
                `${remaining} ${item.unit}`,
                "₹" + (quantity * cost).toLocaleString("en-IN")
            ];

            values.forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value ?? "-";
                row.appendChild(cell);
            });

            const statusCell = document.createElement("td");
            const status = document.createElement("span");

            status.className = isLow
                ? "status low"
                : "status available";

            status.textContent = isLow
                ? "Low Stock"
                : "Available";

            statusCell.appendChild(status);
            row.appendChild(statusCell);

            const actionCell = document.createElement("td");
            const deleteButton = document.createElement("button");

            deleteButton.className = "delete-btn";
            deleteButton.textContent = "Delete";

            deleteButton.addEventListener("click", () => {
                deleteMaterial(item.id);
            });

            actionCell.appendChild(deleteButton);
            row.appendChild(actionCell);

            table.appendChild(row);
        });

        updateStats();
    }

    // UPDATE STATISTICS
    function updateStats() {

        totalMaterials.textContent = materials.length;

        const total = materials.reduce(
            (sum, item) => sum + Number(item.quantity), 0
        );

        const used = materials.reduce(
            (sum, item) => sum + Number(item.used), 0
        );

        const low = materials.filter(item =>
            Number(item.remaining) <= Number(item.alertLevel)
        ).length;

        totalStock.textContent = total;
        usedStock.textContent = used;
        lowStock.textContent = low;
    }

    // DELETE MATERIAL
    async function deleteMaterial(id) {

        if (!confirm("Are you sure you want to delete this material?")) {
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
                throw new Error("Material deletion failed");
            }

            alert("Material deleted successfully!");

            await loadMaterials();

        } catch (error) {
            alert(error.message);
            console.error(error);
        }
    }

    // INITIAL LOAD
    loadMaterials();

});