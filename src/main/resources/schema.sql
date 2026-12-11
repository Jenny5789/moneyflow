-- =====================================================================
-- MoneyFlow 테이블 (H2 MySQL 모드와 MySQL 8 양쪽에서 그대로 동작)
-- IF NOT EXISTS: 이미 테이블이 있으면 건너뛰어요(MySQL 데이터 보존).
-- =====================================================================

-- 회원
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,              -- BCrypt로 암호화된 값
    nickname    VARCHAR(30)  NOT NULL,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
    );

-- 카테고리 (식비, 교통, 급여 ...)
CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT      AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT      NOT NULL,
    name        VARCHAR(30) NOT NULL,
    type        VARCHAR(10) NOT NULL,               -- INCOME(수입) / EXPENSE(지출)
    color_code  VARCHAR(7)  NOT NULL DEFAULT '#6B7280',
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
    );

-- 결제수단 (현금, 카드, 계좌 ...)
CREATE TABLE IF NOT EXISTS payment_methods (
    id          BIGINT      AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT      NOT NULL,
    name        VARCHAR(30) NOT NULL,
    type        VARCHAR(20) NOT NULL,               -- CASH / CHECK_CARD / CREDIT_CARD / ACCOUNT
    active      BOOLEAN     NOT NULL DEFAULT TRUE,  -- 안 쓰는 수단은 지우지 않고 false로 숨김
    CONSTRAINT fk_payment_methods_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
    );

-- 거래 내역
CREATE TABLE IF NOT EXISTS transactions (
    id                 BIGINT       AUTO_INCREMENT PRIMARY KEY,
    user_id            BIGINT       NOT NULL,
    category_id        BIGINT,                      -- 카테고리를 지우면 NULL(미분류)
    payment_method_id  BIGINT,
    type               VARCHAR(10)  NOT NULL,       -- INCOME / EXPENSE
    amount             BIGINT       NOT NULL,       -- 원 단위 정수 (소수점 오차 없음)
    transaction_date   DATE         NOT NULL,
    memo               VARCHAR(255),
    created_at         TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_transactions_amount CHECK (amount > 0),
    CONSTRAINT fk_transactions_user     FOREIGN KEY (user_id)           REFERENCES users (id)           ON DELETE CASCADE,
    CONSTRAINT fk_transactions_category FOREIGN KEY (category_id)       REFERENCES categories (id)      ON DELETE SET NULL,
    CONSTRAINT fk_transactions_payment  FOREIGN KEY (payment_method_id) REFERENCES payment_methods (id) ON DELETE SET NULL,
    INDEX idx_transactions_user_date (user_id, transaction_date)   -- 월별 조회를 빠르게
    );

-- 월별 예산 (회원 1명당 같은 달 예산은 1개)
CREATE TABLE IF NOT EXISTS budgets (
    id             BIGINT     AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT     NOT NULL,
    budget_month   VARCHAR(7) NOT NULL,             -- 'YYYY-MM' 형식. 예) 2026-12
    target_amount  BIGINT     NOT NULL,
    CONSTRAINT uk_budgets_user_month UNIQUE (user_id, budget_month),
    CONSTRAINT fk_budgets_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
    );