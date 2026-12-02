const form = document.querySelector(".calc");
const result = document.querySelector(".result");

// 원 미만 금액은 거부하고 1000.00처럼 정수 원으로 표현되는 값은 허용한다.
function parseWon(value) {
    const text = value.replace(/,/g, "").trim();
    if (!/^\d+(?:\.0+)?$/.test(text)) return null;
    return BigInt(text.split(".")[0]);
}

// 입력 중 천 단위 쉼표를 표시하고 커서 앞의 숫자 위치를 유지한다.
function formatAmount(input) {
    const cursor = input.selectionStart ?? input.value.length;
    const position = input.value.slice(0, cursor).replace(/,/g, "").length;
    const raw = input.value.replace(/,/g, "");
    // 잘못된 입력을 다른 금액으로 바꾸지 않고 계산 시 검증한다.
    if (!/^\d*(?:\.\d*)?$/.test(raw)) return;
    const [integer, fraction] = raw.split(".");
    input.value = integer.replace(/\B(?=(\d{3})+(?!\d))/g, ",")
        + (fraction === undefined ? "" : "." + fraction);
    let caret = 0;
    let count = 0;
    while (caret < input.value.length && count < position) {
        if (input.value[caret] !== ",") count++;
        caret++;
    }
    input.setSelectionRange(caret, caret);
}

for (const selector of [".income", ".pay"]) {
    const input = form.querySelector(selector);
    input.addEventListener("input", event => {
        if (!event.isComposing) formatAmount(input);
    });
    input.addEventListener("compositionend", () => formatAmount(input));
}

form.addEventListener("submit", event => {
    event.preventDefault();
    const income = parseWon(form.querySelector(".income").value);
    const fixed = parseWon(form.querySelector(".pay").value);
    if (income === null || income <= 0n) {
        result.textContent = "월수입은 0원보다 큰 정수 금액을 입력해 주세요.";
        return;
    }
    if (fixed === null) {
        result.textContent = "고정지출은 0원 이상의 정수 금액을 입력해 주세요.";
        return;
    }
    // 정수 원 계산의 정밀도를 유지하고 비율을 소수점 첫째 자리에서 반올림한다.
    const ratio = (fixed * 200n + income) / (income * 2n);
    result.textContent = `월수입 ${income.toLocaleString("ko-KR")}원, 고정지출 ${fixed.toLocaleString("ko-KR")}원 — 고정지출 비율 ${ratio}%`;
});
