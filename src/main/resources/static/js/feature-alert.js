// 사용자 입력을 코드나 HTML로 해석하지 않고 서버의 일회성 문구만 표시한다.
const featureAlert = document.querySelector("[data-feature-alert]");
if (featureAlert) {
    window.alert(featureAlert.textContent);
    featureAlert.remove();
}
