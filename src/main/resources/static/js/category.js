// 현재 페이지의 일부 행만 숨기는 대신 회원·월·카테고리 조건으로 서버에 재조회한다.
document.querySelectorAll(".chips button").forEach(button => {
    button.addEventListener("click", () => {
        const url = new URL(window.location.href);
        if (button.dataset.category) url.searchParams.set("categoryId", button.dataset.category);
        else url.searchParams.delete("categoryId");
        url.searchParams.delete("page");
        window.location.assign(url.toString());
    });
});
