// =============================================================
// 월간 캘린더: 날짜별 합계 + 선택한 날 상세
// =============================================================
let selectedDate = null;          // "2026-12-01"
let dayItems = [];

/** 숫자만 쉼표로 (원 없이) */
function num(n) {
    return Number(n).toLocaleString('ko-KR');
}

/** 날짜 문자열 만들기 (2026, 12, 1 → "2026-12-01") */
function toDateText(year, month, day) {
    return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
}

async function loadCalendar() {
    const { year, month } = MF.getYm();
    const totals = await MF.api(`/api/statistics/calendar?year=${year}&month=${month}`);

    // 날짜로 바로 찾을 수 있게 { "2026-12-01": {합계} } 모양으로 바꿔요
    const byDate = {};
    totals.forEach(t => byDate[t.transactionDate] = t);

    // 선택된 날이 이 달이 아니면: 이번 달이면 오늘, 아니면 1일
    if (!selectedDate || !selectedDate.startsWith(MF.ymText())) {
        selectedDate = MF.today().startsWith(MF.ymText()) ? MF.today() : toDateText(year, month, 1);
    }

    const firstWeekday = new Date(year, month - 1, 1).getDay();   // 1일이 무슨 요일인지 (0=일)
    const lastDay = new Date(year, month, 0).getDate();            // 그 달의 마지막 날

    let html = ['일', '월', '화', '수', '목', '금', '토'].map(w => `<div class="wd">${w}</div>`).join('');
    for (let i = 0; i < firstWeekday; i++) {
        html += '<div class="cell blank"></div>';                  // 1일 앞의 빈칸
    }
    for (let day = 1; day <= lastDay; day++) {
        const date = toDateText(year, month, day);
        const t = byDate[date];
        html += `
            <div class="cell ${date === selectedDate ? 'selected' : ''}" data-date="${date}">
                <div class="day">${day}</div>
                ${t && t.totalIncome > 0 ? `<div class="income">+${num(t.totalIncome)}</div>` : ''}
                ${t && t.totalExpense > 0 ? `<div class="expense">-${num(t.totalExpense)}</div>` : ''}
            </div>`;
    }
    document.getElementById('calendar').innerHTML = html;

    loadDay();
}

/** 선택한 날의 거래 목록 */
async function loadDay() {
    const page = await MF.api(`/api/transactions?date=${selectedDate}&year=${selectedDate.substring(0, 4)}`
        + `&month=${Number(selectedDate.substring(5, 7))}&size=100`);
    dayItems = page.items;

    document.getElementById('dayTitle').textContent = MF.dateLabel(selectedDate) + ' 상세';
    const income = dayItems.filter(t => t.type === 'INCOME').reduce((s, t) => s + t.amount, 0);
    const expense = dayItems.filter(t => t.type === 'EXPENSE').reduce((s, t) => s + t.amount, 0);
    document.getElementById('dayTotal').textContent = `수입 ${MF.won(income)} / 지출 ${MF.won(expense)}`;

    document.getElementById('dayList').innerHTML = dayItems.length === 0
        ? '<p class="empty">이날 거래가 없어요.</p>'
        : dayItems.map(t => `
            <div class="list-row clickable" data-id="${t.id}">
                <span class="chip" style="background:${t.categoryColor || '#9ca3af'}">${MF.esc(t.categoryName || '미분류')}</span>
                <span class="grow">${MF.esc(t.memo || '')}</span>
                <span class="${t.type === 'INCOME' ? 'income' : 'expense'}">${t.type === 'INCOME' ? '+' : '-'}${num(t.amount)}</span>
            </div>`).join('');
}

// 달력 칸 클릭 → 그날 선택
document.getElementById('calendar').addEventListener('click', (e) => {
    const cell = e.target.closest('.cell[data-date]');
    if (!cell) return;
    document.querySelectorAll('.calendar .cell.selected').forEach(c => c.classList.remove('selected'));
    cell.classList.add('selected');
    selectedDate = cell.dataset.date;
    loadDay().catch(err => alert(err.message));
});

// 상세 목록 클릭 → 수정 창
document.getElementById('dayList').addEventListener('click', (e) => {
    const row = e.target.closest('.list-row');
    if (row) openTxModal(dayItems.find(t => t.id === Number(row.dataset.id)));
});

document.addEventListener('tx:saved', () => loadCalendar().catch(err => alert(err.message)));
document.addEventListener('ym:changed', () => loadCalendar().catch(err => alert(err.message)));

loadCalendar().catch(err => alert(err.message));