// =============================================================
// 거래 등록/수정 창 (모든 화면에서 함께 사용)
// 저장에 성공하면 'tx:saved' 이벤트를 보내요.
// 각 화면은 이 이벤트를 듣고 자기 데이터를 다시 불러와요. → 새로고침 없이 화면 갱신
// =============================================================
const txModal = document.getElementById('txModal');
const txForm = document.getElementById('txForm');
let txType = 'EXPENSE';
let txEditingId = null;           // 수정 중인 거래 id (null이면 새로 등록)

/**
 * 창 열기
 * @param tx          수정할 거래 (없으면 새로 등록)
 * @param presetDate  새로 등록할 때 미리 채울 날짜 (캘린더에서 사용)
 */
async function openTxModal(tx = null, presetDate = null) {
    txEditingId = tx ? tx.id : null;
    document.getElementById('txModalTitle').textContent = tx ? '거래 내역 수정' : '거래 내역 등록';
    document.getElementById('txError').textContent = '';
    txForm.reset();

    txForm.amount.value = tx ? Number(tx.amount).toLocaleString('ko-KR') : '';
    txForm.transactionDate.value = tx ? tx.transactionDate : (presetDate || MF.today());
    txForm.memo.value = tx ? (tx.memo || '') : '';

    try {
        await changeTxType(tx ? tx.type : 'EXPENSE', tx ? tx.categoryId : null);
        await loadTxPayments(tx ? tx.paymentMethodId : null);
        txModal.classList.remove('hidden');
        txForm.amount.focus();
    } catch (err) {
        alert(err.message);
    }
}

function closeTxModal() {
    txModal.classList.add('hidden');
}

/** 지출/수입 탭을 바꾸면 그 종류의 카테고리만 보여줘요 */
async function changeTxType(type, selectedCategoryId = null) {
    txType = type;
    document.querySelectorAll('#txTypeTabs button').forEach(b => {
        b.className = (b.dataset.type === type) ? 'active ' + type : '';
    });
    const categories = await MF.api('/api/categories?type=' + type);
    txForm.categoryId.innerHTML = categories
        .map(c => `<option value="${c.id}">${MF.esc(c.name)}</option>`).join('');
    if (selectedCategoryId) {
        txForm.categoryId.value = selectedCategoryId;
    }
}

/** 사용 중인 결제수단 (+ 수정하는 거래가 쓰던 결제수단) */
async function loadTxPayments(selectedId = null) {
    const payments = await MF.api('/api/payment-methods');
    txForm.paymentMethodId.innerHTML = payments
        .filter(p => p.active || p.id === selectedId)
        .map(p => `<option value="${p.id}">${MF.esc(p.name)}</option>`).join('');
    if (selectedId) {
        txForm.paymentMethodId.value = selectedId;
    }
}

document.getElementById('txTypeTabs').addEventListener('click', (e) => {
    const button = e.target.closest('button');
    if (button) changeTxType(button.dataset.type);
});

// 금액: 숫자만 남기고 천 단위 쉼표 붙이기 (12000 → 12,000)
txForm.amount.addEventListener('input', () => {
    const digits = txForm.amount.value.replace(/[^0-9]/g, '');
    txForm.amount.value = digits ? Number(digits).toLocaleString('ko-KR') : '';
});

// 저장
txForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const body = {
        type: txType,
        amount: Number(txForm.amount.value.replace(/,/g, '')),    // 보낼 때는 쉼표 없는 숫자로
        transactionDate: txForm.transactionDate.value,
        categoryId: Number(txForm.categoryId.value) || null,
        paymentMethodId: Number(txForm.paymentMethodId.value) || null,
        memo: txForm.memo.value
    };

    const button = document.getElementById('txSubmit');
    button.disabled = true;
    try {
        if (txEditingId) {
            await MF.api('/api/transactions/' + txEditingId, 'PUT', body);
        } else {
            await MF.api('/api/transactions', 'POST', body);
        }
        closeTxModal();
        MF.toast('저장되었습니다.');
        document.dispatchEvent(new Event('tx:saved'));
    } catch (err) {
        document.getElementById('txError').textContent = err.message;
    } finally {
        button.disabled = false;
    }
});