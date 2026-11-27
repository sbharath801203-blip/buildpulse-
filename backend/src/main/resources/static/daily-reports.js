document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("reportForm");
    const siteSelect = document.getElementById("siteId");
    const photoInput = document.getElementById("photos");
    const preview = document.getElementById("photoPreview");
    const message = document.getElementById("formMessage");
    const submitBtn = document.getElementById("submitBtn");
    const reportTable = document.getElementById("reportTable");

    document.getElementById("reportDate").value =
        new Date().toISOString().split("T")[0];

    // Load construction sites
    async function loadSites() {
        try {
            const response = await fetch("/api/sites");

            if (response.status === 401) {
                window.location.href = "login.html";
                return;
            }

            if (!response.ok) throw new Error("Could not load sites");

            const sites = await response.json();

            siteSelect.innerHTML =
                '<option value="">Select construction site</option>';

            sites.forEach(site => {
                const option = document.createElement("option");
                option.value = site.id;
                option.textContent = site.siteName;
                siteSelect.appendChild(option);
            });

        } catch (error) {
            siteSelect.innerHTML =
                '<option value="">Unable to load sites</option>';
            console.error(error);
        }
    }

    // Preview selected photos
    photoInput.addEventListener("change", () => {
        preview.innerHTML = "";

        Array.from(photoInput.files).forEach(file => {
            if (!file.type.startsWith("image/")) return;

            const image = document.createElement("img");
            image.src = URL.createObjectURL(file);
            image.alt = "Selected construction photo";
            preview.appendChild(image);
        });
    });

    // Load report history
    async function loadReports() {
        try {
            const response = await fetch("/api/daily-reports");

            if (response.status === 401) {
                window.location.href = "login.html";
                return;
            }

            if (!response.ok) throw new Error("Could not load reports");

            const reports = await response.json();
            reportTable.innerHTML = "";

            if (reports.length === 0) {
                reportTable.innerHTML =
                    '<tr><td colspan="5">No reports found.</td></tr>';
                return;
            }

            reports.forEach(report => {
                const row = document.createElement("tr");

                const values = [
                    report.reportDate,
                    report.site?.siteName || "-",
                    report.workType,
                    report.workers,
                    (report.progress ?? 0) + "%"
                ];

                values.forEach(value => {
                    const cell = document.createElement("td");
                    cell.textContent = value ?? "-";
                    row.appendChild(cell);
                });

                reportTable.appendChild(row);
            });

        } catch (error) {
            reportTable.innerHTML =
                '<tr><td colspan="5">Unable to load reports.</td></tr>';
            console.error(error);
        }
    }

    // Submit report
    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const data = new FormData();

        data.append("reportDate",
            document.getElementById("reportDate").value);

        data.append("siteId", siteSelect.value);

        data.append("engineerName",
            document.getElementById("engineerName").value.trim());

        data.append("workType",
            document.getElementById("workType").value);

        data.append("workers",
            document.getElementById("workers").value);

        data.append("progress",
            document.getElementById("progress").value);

        data.append("quantity",
            document.getElementById("quantity").value || "0");

        data.append("unit",
            document.getElementById("unit").value);

        data.append("labourCost",
            document.getElementById("labourCost").value || "0");

        data.append("materialCost",
            document.getElementById("materialCost").value || "0");

        data.append("otherCost",
            document.getElementById("otherCost").value || "0");

        data.append("description",
            document.getElementById("description").value.trim());

        Array.from(photoInput.files).forEach(file => {
            data.append("photos", file);
        });

        try {
            submitBtn.disabled = true;
            submitBtn.textContent = "Submitting...";
            message.textContent = "Sending report...";

            const response = await fetch("/api/daily-reports", {
                method: "POST",
                body: data
            });

            if (response.status === 401) {
                window.location.href = "login.html";
                return;
            }

            if (!response.ok) {
                throw new Error(
                    "Report save API is not ready yet. Backend connection needs to be completed."
                );
            }

            message.textContent = "Report saved successfully!";
            message.style.color = "#4ade80";

            form.reset();
            preview.innerHTML = "";

            document.getElementById("reportDate").value =
                new Date().toISOString().split("T")[0];

            await loadReports();

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "#ff7777";
            console.error(error);

        } finally {
            submitBtn.disabled = false;
            submitBtn.textContent = "Submit Daily Report";
        }
    });

    loadSites();
    loadReports();

});