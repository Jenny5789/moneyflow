// 회원가입 화면
document.getElementById('signupForm').addEventListener('submit', async (event) => {
    event.preventDefault();
    const form = event.target;
    const button = document.getElementById('submitBtn');
    const errorEl = document.getElementById('error');

    errorEl.textContent = '';
    if (form.password.value !== form.passwordConfirm.value) {
        errorEl.textContent = '비밀번호 확인이 일치하지 않습니다.';
        return;
    }

    button.disabled = true;
    try {
        await MF.api('/api/auth/signup', 'POST', {
            email: form.email.value,
            password: form.password.value,
            nickname: form.nickname.value
        });
        alert('회원가입이 완료되었습니다. 로그인해 주세요.');
        location.href = '/login';
    } catch (err) {
        errorEl.textContent = err.message;        // 예) 이미 사용 중인 이메일입니다.
    } finally {
        button.disabled = false;
    }
});