// Replaces the old recommend() on the manager page
window.recommend = async function (projectId) {
    const response = await fetch("/api/recommendation/" + projectId);
    if (!response.ok) return alert("Could not get recommendations. Please try again.");
    const people = await response.json();
    if (people.length === 0) return alert("No suitable employee found for this project.");

    const add = (parent, tag, text, className) => {
        const element = document.createElement(tag);
        element.textContent = text;
        if (className) element.className = className;
        parent.appendChild(element);
        return element;
    };

    const overlay = add(document.body, "div", "", "recommendation-overlay");
    const box = add(overlay, "div", "", "recommendation-box");
    add(box, "h2", "Top matches");

    people.forEach((person, index) => {
        const card = add(box, "div", "", "recommendation-section");
        add(card, "h3", `${index + 1}. ${person.recommendedEmployee} (${person.skillMatch.toFixed(1)}%)`);
        add(card, "p", "Has: " + (person.matchingSkills || "None"));
        add(card, "p", "Needs: " + (person.missingSkills || "None"));
        const button = add(card, "button", "Assign", "primary-btn");
        button.onclick = async () => {
            button.disabled = true;
            const saved = await fetch(`/api/recommendation/${projectId}/assign/${person.employeeId}`,
                { method: "POST" });
            alert(saved.ok ? "Assigned to " + person.recommendedEmployee : "Could not assign.");
            if (saved.ok) overlay.remove();
            else button.disabled = false;
        };
    });

    add(box, "button", "Close", "recommendation-done").onclick = () => overlay.remove();
};