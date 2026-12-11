// =============================================================
// 통계 분석: 카테고리별 비중(도넛) + 순위 + 6개월 추이(막대)
// =============================================================
let statType = 'EXPENSE';

async function loadCategoryStats() {
    const { year, month } = MF.getYm();
    const stats = await MF.api(`/api/statistics/categories?year=${year}&month=${month}&type=${statType}`);

    drawDonut('categoryChart', stats);

    document.getElementById('rankList').innerHTML = stats.length === 0
        ? '<p class="empty">이 달의 내역이 없어요.</p>'
        : stats.map((s, i) => `
            <div class="rank-row">
                <span>${i + 1}.</span>
                <span class="dot" style="background:${s.colorCode}"></span>
                <span class="grow">${MF.esc(s.categoryName)}</span>
                <span>${MF.won(s.totalAmount)}</span>
                <span class="muted">(${s.ratio}%)</span>
            </div>`).join('');
}

async function loadTrends() {
    const { year, month } = MF.getYm();
    const trends = await MF.api(`/api/statistics/trends?year=${year}&month=${month}`);
    drawTrendBars('trendChart', trends);
}

function loadStatistics() {
    loadCategoryStats().catch(err => alert(err.message));
    loadTrends().catch(err => alert(err.message));
}

// 지출/수입 탭
document.getElementById('statTabs').addEventListener('click', (e) => {
    const button = e.target.closest('button');
    if (!button) return;
    document.querySelectorAll('#statTabs button').forEach(b => b.classList.remove('active'));
    button.classList.add('active');
    statType = button.dataset.type;
    loadCategoryStats().catch(err => alert(err.message));
});

document.addEventListener('tx:saved', loadStatistics);
document.addEventListener('ym:changed', loadStatistics);

loadStatistics();