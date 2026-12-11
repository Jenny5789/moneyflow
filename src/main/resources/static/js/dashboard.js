// =============================================================
// 대시보드: 이번 달 요약 + 최근 거래
// =============================================================
const STATUS_TEXT = { OK: '여유', WARNING: '주의', OVER: '초과' };

async function loadSummary() {
    const { year, month } = MF.getYm();
    const s = await MF.api(`/api/statistics/summary?year=${year}&month=${month}`);

    document.getElementById('kpiIncome').textContent = MF.won(s.totalIncome);
    document.getElementById('kpiExpense').textContent = MF.won(s.totalExpense);
    const net = document.getElementById('kpiNet');
    net.textContent = (s.netIncome > 0 ? '+' : '') + MF.won(s.netIncome);

    const budgetBox = document.getElementById('kpiBudget');
    if (s.budgetStatus === 'NONE') {
        budgetBox.innerHTML = `<div class="value muted">-</div><a href="/settings">예산 설정하기 ›</a>`;
        return;
    }
    // 막대는 100%를 넘지 않게 그려요
    const barWidth = Math.min(s.budgetUsageRate, 100);
    budgetBox.innerHTML = `
        <div class="value">${s.budgetUsageRate}% <span class="badge ${s.budgetStatus}">${STATUS_TEXT[s.budgetStatus]}</span></div>
        <div class="progress"><div class="bar ${s.budgetStatus}" style="width:${barWidth}%"></div></div>
        <div class="muted" style="margin-top:6px">예산 ${MF.won(s.budgetAmount)}</div>`;
}

async function loadRecent() {
    const { year, month } = MF.getYm();
    const page = await MF.api(`/api/transactions?year=${year}&month=${month}&size=5`);
    const box = document.getElementById('recentList');
    if (page.items.length === 0) {
        box.innerHTML = '<p class="empty">이번 달 거래 내역이 없어요.</p>';
        return;
    }
    box.innerHTML = page.items.map(t => {
        const isIncome = t.type === 'INCOME';
        return `
            <div class="list-row">
                <span class="muted">${t.transactionDate.substring(5).replace('-', '.')}</span>
                <span class="chip" style="background:${t.categoryColor || '#9ca3af'}">${MF.esc(t.categoryName || '미분류')}</span>
                <span class="grow">${MF.esc(t.memo || '')}</span>
                <span class="amount ${isIncome ? 'income' : 'expense'}">${isIncome ? '+' : '-'}${MF.won(t.amount)}</span>
            </div>`;
    }).join('');
}

// dashboard.js : loadDashboard() 를 아래로 바꾼다 (도넛 차트 추가)
async function loadExpenseChart() {
    const { year, month } = MF.getYm();
    const stats = await MF.api(`/api/statistics/categories?year=${year}&month=${month}&type=EXPENSE`);
    drawDonut('expenseChart', stats);         // charts.js 의 함수
}

function loadDashboard() {
    loadSummary().catch(err => alert(err.message));
    loadRecent().catch(err => alert(err.message));
    loadExpenseChart().catch(err => alert(err.message));
}

// 거래가 저장되거나 달이 바뀌면 전부 다시 불러오기
document.addEventListener('tx:saved', loadDashboard);
document.addEventListener('ym:changed', loadDashboard);

loadDashboard();