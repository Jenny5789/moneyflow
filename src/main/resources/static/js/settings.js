// =============================================================
// 기초 설정 화면: 카테고리 관리 + 결제수단 관리
// =============================================================
const PAYMENT_TYPE_LABEL = { CASH: '현금', CHECK_CARD: '체크카드', CREDIT_CARD: '신용카드', ACCOUNT: '계좌' };

// ---------- 카테고리 ----------
let categoryType = 'EXPENSE';     // 지금 보고 있는 탭
let categories = [];
let editingCategoryId = null;     // 수정 중인 카테고리 id (null이면 '추가' 모드)

const categoryForm = document.getElementById('categoryForm');

async function loadCategories() {
    categories = await MF.api('/api/categories?type=' + categoryType);
    const box = document.getElementById('categoryList');
    if (categories.length === 0) {
        box.innerHTML = '<p class="empty">카테고리가 없어요.</p>';
        return;
    }
    box.innerHTML = categories.map(c => `
        <div class="list-row">
            <span class="dot" style="background:${c.colorCode}"></span>
            <span class="grow">${MF.esc(c.name)}</span>
            <span class="muted">${c.colorCode}</span>
            <button class="btn btn-sm" data-action="edit" data-id="${c.id}">수정</button>
            <button class="btn btn-sm btn-danger" data-action="delete" data-id="${c.id}">삭제</button>
        </div>`).join('');
}

// 지출/수입 탭 전환
document.getElementById('categoryTabs').addEventListener('click', (e) => {
    const button = e.target.closest('button');
    if (!button) return;
    document.querySelectorAll('#categoryTabs button').forEach(b => b.classList.remove('active'));
    button.classList.add('active');
    categoryType = button.dataset.type;
    resetCategoryForm();
    loadCategories();
});

// 목록의 [수정] [삭제] 버튼 (이벤트를 목록 전체에 한 번만 걸어요)
document.getElementById('categoryList').addEventListener('click', async (e) => {
    const button = e.target.closest('button[data-action]');
    if (!button) return;
    const category = categories.find(c => c.id === Number(button.dataset.id));

    if (button.dataset.action === 'edit') {
        editingCategoryId = category.id;
        categoryForm.name.value = category.name;
        categoryForm.colorCode.value = category.colorCode.toLowerCase();
        document.getElementById('categorySubmit').textContent = '수정 저장';
        document.getElementById('categoryCancel').classList.remove('hidden');
    } else if (button.dataset.action === 'delete') {
        if (!confirm(`'${category.name}' 카테고리를 삭제할까요?\n기존 거래 내역은 '미분류'로 남아요.`)) return;
        try {
            await MF.api('/api/categories/' + category.id, 'DELETE');
            MF.toast('삭제되었습니다.');
            loadCategories();
        } catch (err) {
            alert(err.message);
        }
    }
});

// 추가 또는 수정 저장
categoryForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const body = { name: categoryForm.name.value, type: categoryType, colorCode: categoryForm.colorCode.value };
    try {
        if (editingCategoryId) {
            await MF.api('/api/categories/' + editingCategoryId, 'PUT', body);
        } else {
            await MF.api('/api/categories', 'POST', body);
        }
        MF.toast('저장되었습니다.');
        resetCategoryForm();
        loadCategories();
    } catch (err) {
        alert(err.message);
    }
});

document.getElementById('categoryCancel').addEventListener('click', resetCategoryForm);

function resetCategoryForm() {
    editingCategoryId = null;
    categoryForm.reset();
    document.getElementById('categorySubmit').textContent = '+ 추가';
    document.getElementById('categoryCancel').classList.add('hidden');
}

// ---------- 결제수단 ----------
let payments = [];
let editingPaymentId = null;
const paymentForm = document.getElementById('paymentForm');

async function loadPayments() {
    payments = await MF.api('/api/payment-methods');
    document.getElementById('paymentList').innerHTML = payments.map(p => `
        <div class="list-row">
            <span class="grow">${MF.esc(p.name)} <span class="muted">(${PAYMENT_TYPE_LABEL[p.type]})</span></span>
            <label class="inline">
                <input type="checkbox" data-action="toggle" data-id="${p.id}" ${p.active ? 'checked' : ''}> 사용
            </label>
            <button class="btn btn-sm" data-action="edit" data-id="${p.id}">수정</button>
        </div>`).join('');
}

document.getElementById('paymentList').addEventListener('click', async (e) => {
    const target = e.target.closest('[data-action]');
    if (!target) return;
    const payment = payments.find(p => p.id === Number(target.dataset.id));

    if (target.dataset.action === 'toggle') {
        // 체크박스를 누르면 active 값만 바꿔서 저장
        try {
            await MF.api('/api/payment-methods/' + payment.id, 'PUT',
                { name: payment.name, type: payment.type, active: target.checked });
            MF.toast(target.checked ? '사용으로 바꿨어요.' : '숨김으로 바꿨어요.');
            loadPayments();
        } catch (err) {
            alert(err.message);
        }
    } else if (target.dataset.action === 'edit') {
        editingPaymentId = payment.id;
        paymentForm.name.value = payment.name;
        paymentForm.type.value = payment.type;
        document.getElementById('paymentSubmit').textContent = '수정 저장';
        document.getElementById('paymentCancel').classList.remove('hidden');
    }
});

paymentForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const body = { name: paymentForm.name.value, type: paymentForm.type.value };
    try {
        if (editingPaymentId) {
            const current = payments.find(p => p.id === editingPaymentId);
            await MF.api('/api/payment-methods/' + editingPaymentId, 'PUT', { ...body, active: current.active });
        } else {
            await MF.api('/api/payment-methods', 'POST', body);
        }
        MF.toast('저장되었습니다.');
        resetPaymentForm();
        loadPayments();
    } catch (err) {
        alert(err.message);
    }
});

document.getElementById('paymentCancel').addEventListener('click', resetPaymentForm);

function resetPaymentForm() {
    editingPaymentId = null;
    paymentForm.reset();
    document.getElementById('paymentSubmit').textContent = '+ 추가';
    document.getElementById('paymentCancel').classList.add('hidden');
}

// settings.js : 맨 아래 '처음 화면이 열릴 때' 부분을 아래로 변경

// ---------- 월 예산 ----------
const budgetForm = document.getElementById('budgetForm');

async function loadBudget() {
    const { year, month } = MF.getYm();
    document.getElementById('budgetTitle').textContent = `${year}년 ${month}월 목표 지출 예산`;
    const budget = await MF.api('/api/budgets?month=' + MF.ymText());
    budgetForm.targetAmount.value = budget ? Number(budget.targetAmount).toLocaleString('ko-KR') : '';
}

// 금액 입력 중 천 단위 쉼표
budgetForm.targetAmount.addEventListener('input', () => {
    const digits = budgetForm.targetAmount.value.replace(/[^0-9]/g, '');
    budgetForm.targetAmount.value = digits ? Number(digits).toLocaleString('ko-KR') : '';
});

budgetForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
        await MF.api('/api/budgets', 'PUT', {
            budgetMonth: MF.ymText(),
            targetAmount: Number(budgetForm.targetAmount.value.replace(/,/g, ''))
        });
        MF.toast('예산을 저장했습니다.');
    } catch (err) {
        alert(err.message);
    }
});

document.addEventListener('ym:changed', loadBudget);     // 상단 바에서 달을 바꾸면 그 달 예산 표시

// ---------- 처음 화면이 열릴 때 ----------
loadBudget();
loadCategories();
loadPayments();