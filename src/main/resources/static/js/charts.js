// =============================================================
// 차트 그리기 도우미 (Chart.js 라이브러리 사용)
// https://www.chartjs.org
// =============================================================
const chartInstances = {};          // 다시 그릴 때 이전 차트를 지우기 위해 보관

function resetChart(canvasId) {
    if (chartInstances[canvasId]) {
        chartInstances[canvasId].destroy();
    }
}

/** 도넛(원형) 차트: 카테고리별 비중 */
function drawDonut(canvasId, stats) {
    resetChart(canvasId);
    chartInstances[canvasId] = new Chart(document.getElementById(canvasId), {
        type: 'doughnut',
        data: {
            labels: stats.map(s => s.categoryName),
            datasets: [{
                data: stats.map(s => s.totalAmount),
                backgroundColor: stats.map(s => s.colorCode)      // DB에 저장된 카테고리 색 그대로
            }]
        },
        options: {
            maintainAspectRatio: false,
            plugins: {
                legend: { position: 'right' },
                tooltip: { callbacks: { label: (ctx) => `${ctx.label}: ${MF.won(ctx.raw)}` } }
            }
        }
    });
}

/** 막대 차트: 최근 6개월 수입·지출 */
function drawTrendBars(canvasId, trends) {
    resetChart(canvasId);
    chartInstances[canvasId] = new Chart(document.getElementById(canvasId), {
        type: 'bar',
        data: {
            labels: trends.map(t => Number(t.month.substring(5)) + '월'),    // "2026-07" → "7월"
            datasets: [
                { label: '수입', data: trends.map(t => t.totalIncome), backgroundColor: '#2563c9' },
                { label: '지출', data: trends.map(t => t.totalExpense), backgroundColor: '#c9372f' }
            ]
        },
        options: {
            maintainAspectRatio: false,
            scales: { y: { ticks: { callback: (v) => (v / 10000) + '만' } } },
            plugins: { tooltip: { callbacks: { label: (ctx) => `${ctx.dataset.label}: ${MF.won(ctx.raw)}` } } }
        }
    });
}