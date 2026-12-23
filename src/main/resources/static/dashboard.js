(async () => {
    const make = (parent, tag, className, text = "") => {
        const element = document.createElement(tag);
        element.className = className;
        element.textContent = text;
        parent.appendChild(element);
        return element;
    };
    const getJson = async url => (await fetch(url)).json();

    const toggle = make(document.body, "button", "theme-toggle", "🌓 Theme");
    if (localStorage.getItem("dark") === "yes") document.body.classList.add("dark");
    toggle.onclick = () => localStorage.setItem("dark",
        document.body.classList.toggle("dark") ? "yes" : "no");

    const cards = document.querySelector(".cards");
    const charts = document.createElement("div");
    charts.className = "charts";
    cards.after(charts);

    const barChart = (title, counts, onClick) => {
        const section = make(charts, "div", "section");
        make(section, "h2", "", title);
        const max = Math.max(1, ...Object.values(counts));
        Object.entries(counts).sort((a, b) => b[1] - a[1]).forEach(([name, count]) => {
            const row = make(section, "button", "bar");
            make(row, "span", "", name);
            const fill = make(make(row, "span", "track"), "span", "fill");
            make(row, "strong", "", count);
            setTimeout(() => fill.style.width = (100 * count / max) + "%", 50);
            row.onclick = () => onClick(name);
        });
        return section;
    };

    if (document.getElementById("employeeTable")) {
        const people = await getJson("/api/employees");
        const departments = {}, skills = {};
        people.forEach(p => {
            departments[p.department] = (departments[p.department] || 0) + 1;
            new Set(p.skills.map(s => s.skillName)).forEach(s => skills[s] = (skills[s] || 0) + 1);
        });
        barChart("Departments (click to filter)", departments, name => {
            const box = document.getElementById("employeeSearch");
            box.value = box.value === name ? "" : name;
            searchEmployees();
            box.scrollIntoView({ behavior: "smooth" });
        });
        let who;
        const section = barChart("Team skills (click to see who)", skills, skill => {
            who.textContent = skill + ": " + people
                .filter(p => p.skills.some(s => s.skillName === skill))
                .map(p => p.name).join(", ");
        });
        who = make(section, "p", "");
    } else {
        const id = new URLSearchParams(location.search).get("id");
        const [me, projects] = await Promise.all([getJson("/api/employees/" + id), getJson("/api/projects")]);
        const mine = me.skills.map(s => s.skillName.toLowerCase().trim());
        const ready = {};
        projects.forEach(p => {
            const need = p.requiredSkills.map(s => s.skillName.toLowerCase().trim());
            ready[p.projectName] = need.length
                ? Math.round(100 * need.filter(s => mine.includes(s)).length / need.length) : 0;
        });
        const values = Object.values(ready);
        const average = values.length ? Math.round(values.reduce((a, b) => a + b, 0) / values.length) : 0;
        const section = make(charts, "div", "section");
        make(section, "h2", "", "Overall readiness");
        const ring = make(section, "div", "ring");
        ring.style.setProperty("--value", average);
        make(ring, "span", "", average + "%");
        barChart("Project readiness % (click for details)", ready, () =>
            document.getElementById("projects").scrollIntoView({ behavior: "smooth" }));
    }
})();