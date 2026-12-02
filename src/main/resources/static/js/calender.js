const calendar = document.querySelector(".calendar");
const title = calendar.querySelector(".date");
const daysBox = calendar.querySelector(".days");
const popup = calendar.querySelector(".popup");

// 서버가 넘겨준 일별 합계 (없으면 빈 달력)
const data = {};
calendar.querySelectorAll(".day-data li").forEach(li => {
    if (li.dataset.date) data[li.dataset.date] = li.dataset;
});

const serverMonth = calendar.dataset.month;
let current = serverMonth ? new Date(serverMonth + "-01T00:00:00") : new Date();
current.setDate(1);

const pad = n => String(n).padStart(2, "0");
const won = v => Number(v || 0).toLocaleString("ko-KR") + "원";

function render() {
    const year = current.getFullYear();
    const month = current.getMonth();
    const offset = (new Date(year, month, 1).getDay() + 6) % 7; // 월요일 시작
    const last = new Date(year, month + 1, 0).getDate();

    title.textContent = `${year}년 ${month + 1}월`;
    daysBox.innerHTML = "";
    popup.hidden = true;

    const cells = Math.ceil((offset + last) / 7) * 7;
    for (let i = 0; i < cells; i++) {
        const day = i - offset + 1;
        const cell = document.createElement("button");
        cell.type = "button";
        cell.className = "day";
        if (day < 1 || day > last) {
            cell.classList.add("blank");
            cell.disabled = true;
        } else {
            const key = `${year}-${pad(month + 1)}-${pad(day)}`;
            const info = data[key];
            cell.textContent = day;
            if (info && (Number(info.income) || Number(info.expense))) cell.classList.add("has-data");
            cell.addEventListener("click", () => {
                popup.querySelector(".popup-date").textContent = key;
                popup.querySelector(".popup-income").textContent = won(info && info.income);
                popup.querySelector(".popup-expense").textContent = won(info && info.expense);
                const link = popup.querySelector(".popup-transactions");
                const url = new URL(link.href);
                url.searchParams.set("date", key);
                link.href = url.toString();
                popup.hidden = false;
            });
        }
        daysBox.appendChild(cell);
    }
}

function move(step) {
    current.setMonth(current.getMonth() + step);
    // 월 변경은 서버에 재조회하여 해당 월의 실제 거래 합계를 받는다.
    const url = new URL(window.location.href);
    url.searchParams.set("month", `${current.getFullYear()}-${pad(current.getMonth() + 1)}`);
    window.location.assign(url.toString());
}

calendar.querySelector(".prev").addEventListener("click", () => move(-1));
calendar.querySelector(".next").addEventListener("click", () => move(1));
popup.querySelector(".close").addEventListener("click", () => { popup.hidden = true; });
render();
