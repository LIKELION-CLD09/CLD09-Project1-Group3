const buttons = document.querySelectorAll(".chips button");
const rows = document.querySelectorAll(".rows tr");
const empty = document.querySelector(".empty-msg");

function select(button) {
    let shown = 0;
    buttons.forEach(b => b.classList.toggle("on", b === button));
    rows.forEach(row => {
        row.hidden = !button || row.dataset.category !== button.dataset.category;
        if (!row.hidden) shown++;
    });
    empty.hidden = shown > 0;
}

buttons.forEach(b => b.addEventListener("click", () => select(b)));
select([...buttons].find(b => !b.hidden));
