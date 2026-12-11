// 로그인 화면
document.getElementById('loginForm').addEventListener('submit', async (event) => {
    event.preventDefault();                       // 폼의 기본 동작(페이지 이동) 막기
    const form = event.target;
    const button = document.getElementById('submitBtn');
    const errorEl = document.getElementById('error');

    errorEl.textContent = '';
    button.disabled = true;                       // 두 번 눌리지 않게
    button.textContent = '로그인 중...';
    try {
        await MF.api('/api/auth/login', 'POST', {
            email: form.email.value,
            password: form.password.value
        });
        location.href = '/';
    } catch (err) {
        errorEl.textContent = err.message;
    } finally {
        button.disabled = false;
        button.textContent = '로그인';
    }
});