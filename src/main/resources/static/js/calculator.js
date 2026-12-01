const form = document.querySelector(".calc");
const pays = form.querySelector(".pays");
const result = document.querySelector(".result");

form.querySelector(".add").addEventListener("click", () => {
    const n = pays.children.length + 1;
    pays.insertAdjacentHTML("beforeend",
        `<label>고정지출 ${n} <input type="number" class="pay" min="0"></label>`);
});

form.addEventListener("submit", event => {
    event.preventDefault();
    const income = Number(form.querySelector(".income").value);
    const total = [...form.querySelectorAll(".pay")]
        .reduce((sum, input) => sum + Number(input.value), 0);
    if (income <= 0 || total < 0) {
        result.textContent = "수입은 0보다 큰 금액을 입력해 주세요.";
        return;
    }
    const ratio = (total / income * 100).toFixed(1);
    result.textContent = `고정지출 ${total.toLocaleString("ko-KR")}원, 수입의 ${ratio}%`;
});
