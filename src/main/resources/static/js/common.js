// =============================================================
// 모든 화면이 함께 쓰는 도우미 함수 모음 (MF = MoneyFlow)
// =============================================================
const MF = {

    /**
     * REST API 호출 도우미.
     * 서버 응답 { success, data, message } 에서 data 만 돌려주고,
     * 실패하면 message 를 담은 오류를 던져요.
     */
    async api(url, method = 'GET', body) {
        const options = { method, headers: {} };
        if (body !== undefined) {
            options.headers['Content-Type'] = 'application/json';
            options.body = JSON.stringify(body);
        }

        const res = await fetch(url, options);
        // 로그인이 풀렸으면 로그인 화면으로 (로그인 요청 자체의 실패는 제외)
        if (res.status === 401 && !url.startsWith('/api/auth/login')) {
            location.href = '/login';
            throw new Error('로그인이 필요합니다.');
        }

        const json = await res.json();
        if (!json.success) {
            throw new Error(json.message || '요청을 처리하지 못했습니다.');
        }
        return json.data;
    },

    /** 사용자가 입력한 글자를 HTML에 넣기 전에 안전하게 바꿔요 (<script> 같은 글자 무력화) */
    esc(text) {
        const div = document.createElement('div');
        div.textContent = text ?? '';
        return div.innerHTML;
    },

    /** 12000 → "12,000원" */
    won(n) {
        return Number(n || 0).toLocaleString('ko-KR') + '원';
    },

    /** 화면 아래에 잠깐 알림 메시지 표시 */
    toast(message) {
        const el = document.createElement('div');
        el.className = 'toast';
        el.textContent = message;
        document.body.appendChild(el);
        setTimeout(() => el.remove(), 2000);
    },

    async logout() {
        await MF.api('/api/auth/logout', 'POST');
        location.href = '/login';
    },

    // ---------- 날짜 ----------

    /** 오늘 날짜 "2026-12-07" */
    today() {
        const d = new Date();
        return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
    },

    /** "2026-12-01" → "12월 1일 (화)" */
    dateLabel(dateText) {
        const d = new Date(dateText + 'T00:00:00');
        const week = ['일', '월', '화', '수', '목', '금', '토'][d.getDay()];
        return `${d.getMonth() + 1}월 ${d.getDate()}일 (${week})`;
    },

    // ---------- 상단 바의 '기준 연·월' ----------
    // 모든 화면이 같은 달을 보도록 브라우저(sessionStorage)에 저장해 둬요.

    getYm() {
        const saved = sessionStorage.getItem('mf.ym');           // 예) "2026-12"
        if (saved) {
            const [year, month] = saved.split('-').map(Number);
            return { year, month };
        }
        const now = new Date();
        return { year: now.getFullYear(), month: now.getMonth() + 1 };
    },

    /** delta: -1 이전 달, +1 다음 달, 0 이번 달 */
    moveMonth(delta) {
        let { year, month } = MF.getYm();
        if (delta === 0) {
            const now = new Date();
            year = now.getFullYear();
            month = now.getMonth() + 1;
        } else {
            month += delta;
            if (month < 1) { month = 12; year--; }
            if (month > 12) { month = 1; year++; }
        }
        sessionStorage.setItem('mf.ym', `${year}-${month}`);
        MF.renderMonthLabel();
        document.dispatchEvent(new Event('ym:changed'));        // 화면들에게 "달이 바뀌었어요" 알리기
    },

    /** 기준 연·월을 "2026-12" 형식 문자열로 */
    ymText() {
        const { year, month } = MF.getYm();
        return `${year}-${String(month).padStart(2, '0')}`;
    },

    renderMonthLabel() {
        const label = document.getElementById('monthLabel');
        if (label) {
            const { year, month } = MF.getYm();
            label.textContent = `${year}년 ${month}월`;
        }
    }
};

MF.renderMonthLabel();