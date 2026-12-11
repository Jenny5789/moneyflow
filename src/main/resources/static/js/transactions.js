// =============================================================
// 거래 내역 화면: 필터 + 날짜별 목록 + 페이지 이동
// =============================================================
const filter = { type: '', categoryId: '', paymentMethodId: '', keyword: '', page: 1 };
let txItems = [];

/** 필터의 카테고리·결제수단 선택 목록 채우기 */
async function loadFilterOptions() {
    const [categories, payments] = await Promise.all([
        MF.api('/api/categories'),
        MF.api('/api/payment-methods')
    ]);
    document.getElementById('categoryFilter').innerHTML += categories
        .map(c => `<option value="${c.id}">${c.type === 'INCOME' ? '[수입] ' : '[지출] '}${MF.esc(c.name)}</option>`).join('');
    document.getElementById('paymentFilter').innerHTML += payments
        .map(p => `<option value="${p.id}">${MF.esc(p.name)}</option>`).join('');
}

/** 서버에서 거래 목록 가져오기 */
async function loadTransactions() {
    const { year, month } = MF.getYm();
    const params = new URLSearchParams({ year, month, page: filter.page, size: 10 });
    if (filter.type) params.append('type', filter.type);
    if (filter.categoryId) params.append('categoryId', filter.categoryId);
    if (filter.paymentMethodId) params.append('paymentMethodId', filter.paymentMethodId);
    if (filter.keyword) params.append('keyword', filter.keyword);

    try {
        const result = await MF.api('/api/transactions?' + params);
        txItems = result.items;
        renderList();
        renderPager(result);
    } catch (err) {
        alert(err.message);
    }
}

/** 날짜별로 묶어서 그리기 */
function renderList() {
    const box = document.getElementById('txList');
    if (txItems.length === 0) {
        box.innerHTML = `<div class="empty">거래 내역이 없어요.<br><br>
            <button class="btn btn-primary" onclick="openTxModal()">+ 내역 추가</button></div>`;
        return;
    }

    // { "2026-12-01": [거래, 거래], "2026-11-30": [거래] }
    const groups = {};
    txItems.forEach(t => {
        if (!groups[t.transactionDate]) groups[t.transactionDate] = [];
        groups[t.transactionDate].push(t);
    });

    box.innerHTML = Object.entries(groups).map(([date, list]) => {
        const income = list.filter(t => t.type === 'INCOME').reduce((sum, t) => sum + t.amount, 0);
        const expense = list.filter(t => t.type === 'EXPENSE').reduce((sum, t) => sum + t.amount, 0);
        return `
            <div class="date-head">
                <span>${MF.dateLabel(date)}</span>
                <span class="muted">수입 ${MF.won(income)} / 지출 ${MF.won(expense)}</span>
            </div>
            ${list.map(rowHtml).join('')}`;
    }).join('');
}

function rowHtml(t) {
    const isIncome = t.type === 'INCOME';
    return `
        <div class="list-row clickable" data-id="${t.id}">
            <span class="chip" style="background:${t.categoryColor || '#9ca3af'}">${MF.esc(t.categoryName || '미분류')}</span>
            <span class="grow">${MF.esc(t.memo || '')}</span>
            <span class="muted">${MF.esc(t.paymentMethodName || '-')}</span>
            <span class="amount ${isIncome ? 'income' : 'expense'}">${isIncome ? '+' : '-'}${MF.won(t.amount)}</span>
            <button class="btn btn-sm btn-danger" data-delete="${t.id}" title="삭제">×</button>
        </div>`;
}

function renderPager(result) {
    const pager = document.getElementById('pager');
    if (result.totalPages <= 1) {
        pager.innerHTML = '';
        return;
    }
    let html = `<button class="btn btn-sm" data-page="${result.page - 1}" ${result.page === 1 ? 'disabled' : ''}>‹</button>`;
    for (let p = 1; p <= result.totalPages; p++) {
        html += `<button class="btn btn-sm ${p === result.page ? 'active' : ''}" data-page="${p}">${p}</button>`;
    }
    html += `<button class="btn btn-sm" data-page="${result.page + 1}" ${result.page === result.totalPages ? 'disabled' : ''}>›</button>`;
    pager.innerHTML = html;
}

// ---------- 이벤트 ----------

// 목록 클릭: × 이면 삭제, 그 외는 수정 창 열기
document.getElementById('txList').addEventListener('click', async (e) => {
    const deleteButton = e.target.closest('[data-delete]');
    if (deleteButton) {
        if (!confirm('이 거래 내역을 삭제할까요?')) return;
        try {
            await MF.api('/api/transactions/' + deleteButton.dataset.delete, 'DELETE');
            MF.toast('삭제되었습니다.');
            loadTransactions();
        } catch (err) {
            alert(err.message);
        }
        return;
    }
    const row = e.target.closest('.list-row');
    if (row) {
        openTxModal(txItems.find(t => t.id === Number(row.dataset.id)));
    }
});

document.getElementById('pager').addEventListener('click', (e) => {
    const button = e.target.closest('[data-page]');
    if (button && !button.disabled) {
        filter.page = Number(button.dataset.page);
        loadTransactions();
    }
});

// 필터가 바뀌면 1페이지부터 다시 검색
function changeFilter(key, value) {
    filter[key] = value;
    filter.page = 1;
    loadTransactions();
}

document.getElementById('typeFilter').addEventListener('click', (e) => {
    const button = e.target.closest('button');
    if (!button) return;
    document.querySelectorAll('#typeFilter button').forEach(b => b.classList.remove('active'));
    button.classList.add('active');
    changeFilter('type', button.dataset.type);
});
document.getElementById('categoryFilter').addEventListener('change', (e) => changeFilter('categoryId', e.target.value));
document.getElementById('paymentFilter').addEventListener('change', (e) => changeFilter('paymentMethodId', e.target.value));

// 메모 검색: 글자를 칠 때마다 요청하지 않고, 입력이 0.3초 멈추면 검색 (디바운스)
let keywordTimer;
document.getElementById('keywordFilter').addEventListener('input', (e) => {
    clearTimeout(keywordTimer);
    keywordTimer = setTimeout(() => changeFilter('keyword', e.target.value.trim()), 300);
});

// 거래가 저장되거나 달이 바뀌면 다시 불러오기
document.addEventListener('tx:saved', loadTransactions);
document.addEventListener('ym:changed', () => {
    filter.page = 1;
    loadTransactions();
});

// ---------- 처음 화면이 열릴 때 ----------
loadFilterOptions();
loadTransactions();