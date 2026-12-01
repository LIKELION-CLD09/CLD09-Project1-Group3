const calender = document.querySelector(".calender"),
        date = document.querySelector(".date"),
        daysContainer = document.querySelector(".days"),
        prev = document.querySelector(".prev"),
        next = document.querySelector(".next");

let today = new Date();
let month = today.getMonth();
let year = today.getFullYear();

const months = [
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
];

function initCalender(){
    const firstDay = new Date(year, month, 1);
    const lastDay = new Date(year, month+1, 0);
    const prevLastDay = new Date(year, month, 0);
    const prevLastDays = prevLastDay.getDate();
    const lastDate = lastDay.getDate();
    const day = firstDay.getDate();
    const nextDays = 7 - lastDay.getDay() - 1;

    date.innerHTML = months[month] + " " + year;


    let days = "";

    for(let x = day; x > 0; x--){
        days = `<div class="day prev-date">${prevDays - x + 1}</div>`;
    }

    for(let i=1; i<lastDate; i++){
        days += `<div class="day">${i}</div>`;
    }

    for(let j=1; j<=nextDays; j++){
        days += `<div class="day next-date">${j}</div>`;
    }

    daysContainer.innerHTML = days;
}

initCalender();

function prevMonth(){
    month--;
    if(month<0){
        month=11;
        year--;
    }
    initCalender();
}

function nextMonth(){
    month++;
    if(month>11){
        month=0;
        year++;
    }
    initCalender();
}

prev.addEventListener("click", prevMonth);
next.addEventListener("click", nextMonth);