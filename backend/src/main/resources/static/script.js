console.log("BUILD PULSE PROJECTS JS LOADED");
document.addEventListener("DOMContentLoaded", function () {

    console.log("BuildPulse Application Loaded!");

    // Smooth scrolling
    document.querySelectorAll('a[href^="#"]').forEach(link => {

        link.addEventListener("click", function (event) {

            const target = document.querySelector(
                this.getAttribute("href")
            );

            if (target) {
                event.preventDefault();

                target.scrollIntoView({
                    behavior: "smooth"
                });
            }
        });
    });

    // Company Registration
    const registerForm = document.getElementById("registerForm");

    if (!registerForm) {
        return;
    }

    const registerButton = document.getElementById("registerButton");
    const message = document.getElementById("registerMessage");

    registerForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        message.textContent = "";
        message.style.color = "";

        const companyName =
            document.getElementById("companyName").value.trim();

        const ownerName =
            document.getElementById("ownerName").value.trim();

        const email =
            document.getElementById("email").value.trim();

        const phone =
            document.getElementById("phone").value.trim();

        const password =
            document.getElementById("password").value;

        const confirmPassword =
            document.getElementById("confirmPassword").value;

        // Validate required fields
        if (!companyName || !ownerName || !email ||
            !phone || !password) {

            message.style.color = "red";
            message.textContent = "Please fill all required fields.";
            return;
        }

        // Password validation
        if (password !== confirmPassword) {

            message.style.color = "red";
            message.textContent = "Passwords do not match!";
            return;
        }

        if (password.length < 8) {

            message.style.color = "red";
            message.textContent =
                "Password must contain at least 8 characters.";

            return;
        }

        // Registration data
        const companyData = {

            companyName: companyName,

            companyEmail: email,

            ownerName: ownerName,

            ownerEmail: email,

            phone: phone,

            password: password
        };

        try {

            registerButton.disabled = true;
            registerButton.textContent = "Registering...";

            const response = await fetch(
                "http://localhost:8080/api/companies/register",
                {
                    method: "POST",

                    headers: {
                        "Content-Type": "application/json"
                    },

                    body: JSON.stringify(companyData)
                }
            );

            const result = await response.json();

            if (!response.ok) {

                throw new Error(
                    result.message || "Company registration failed."
                );
            }

            message.style.color = "green";

            message.textContent =
                result.message +
                " Workspace ID: " +
                result.workspaceId;

            // Show workspace ID to the user
            alert(
                "Registration Successful!\n\n" +
                "Workspace ID: " + result.workspaceId +
                "\nEmail: " + result.ownerEmail +
                "\n\nPlease save your Workspace ID."
            );

            registerForm.reset();

        } catch (error) {

            console.error("Registration Error:", error);

            message.style.color = "red";

            message.textContent =
                error.message ||
                "Unable to connect to BuildPulse server.";

        } finally {

            registerButton.disabled = false;

            registerButton.textContent =
                "Create Company Account →";
        }

    });

});