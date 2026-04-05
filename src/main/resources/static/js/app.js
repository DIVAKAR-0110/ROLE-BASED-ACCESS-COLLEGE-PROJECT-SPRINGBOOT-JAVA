document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll("[data-confirm]").forEach((form) => {
        form.addEventListener("submit", (event) => {
            const message = form.getAttribute("data-confirm") || "Are you sure?";
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    document.querySelectorAll("[data-password-toggle]").forEach((button) => {
        button.addEventListener("click", () => {
            const targetId = button.getAttribute("data-password-toggle");
            const input = document.getElementById(targetId);
            if (!input) {
                return;
            }
            const isPassword = input.getAttribute("type") === "password";
            input.setAttribute("type", isPassword ? "text" : "password");
            button.setAttribute("aria-pressed", String(isPassword));
            button.textContent = isPassword ? "Hide" : "Show";
        });
    });

    document.querySelectorAll("select[data-course-target]").forEach((select) => {
        const updateCourse = () => {
            const targetId = select.getAttribute("data-course-target");
            const target = document.getElementById(targetId);
            const selectedOption = select.options[select.selectedIndex];
            if (!target || !selectedOption) {
                return;
            }
            const course = selectedOption.getAttribute("data-course");
            if (course) {
                target.value = course;
            }
        };
        select.addEventListener("change", updateCourse);
        updateCourse();
    });

    const observer = new IntersectionObserver((entries) => {
        entries.forEach((entry) => {
            if (entry.isIntersecting) {
                entry.target.classList.add("is-visible");
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.12 });

    document.querySelectorAll(".reveal").forEach((element) => observer.observe(element));
});
