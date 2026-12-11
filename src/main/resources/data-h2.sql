-- =====================================================================
-- H2 전용 샘플 데이터 (서버가 켜질 때마다 새로 들어가요)
-- 데모 계정: demo@moneyflow.com / password1234
-- 날짜는 '이번 달' 기준으로 계산하므로 언제 실행해도 이번 달 데이터가 보여요.
-- =====================================================================

-- 1) 데모 회원 (비밀번호 password1234 를 BCrypt로 암호화한 값)
INSERT INTO users (email, password, nickname)
VALUES ('demo@moneyflow.com', '$2a$10$HfKaq5IJan6T/gl/z1V.Cu7TRZNTNtHD7.Fsa5XdspEr7WH4x4cFy', '데모학생');

SET @uid = (SELECT id FROM users WHERE email = 'demo@moneyflow.com');

-- 2) 카테고리 (회원가입 때 자동으로 만들어지는 기본 카테고리와 같아요)
INSERT INTO categories (user_id, name, type, color_code) VALUES
     (@uid, '식비',      'EXPENSE', '#EF4444'),
     (@uid, '교통',      'EXPENSE', '#3B82F6'),
     (@uid, '주거',      'EXPENSE', '#8B5CF6'),
     (@uid, '쇼핑',      'EXPENSE', '#F59E0B'),
     (@uid, '문화·여가', 'EXPENSE', '#10B981'),
     (@uid, '기타',      'EXPENSE', '#6B7280'),
     (@uid, '급여',      'INCOME',  '#2563EB'),
     (@uid, '용돈',      'INCOME',  '#14B8A6'),
     (@uid, '기타수입',  'INCOME',  '#64748B');

-- 3) 결제수단
INSERT INTO payment_methods (user_id, name, type, active) VALUES
      (@uid, '현금',        'CASH',        TRUE),
      (@uid, '체크카드',    'CHECK_CARD',  TRUE),
      (@uid, '주거래 계좌', 'ACCOUNT',     TRUE);

SET @food   = (SELECT id FROM categories WHERE user_id = @uid AND name = '식비');
SET @trans  = (SELECT id FROM categories WHERE user_id = @uid AND name = '교통');
SET @house  = (SELECT id FROM categories WHERE user_id = @uid AND name = '주거');
SET @shop   = (SELECT id FROM categories WHERE user_id = @uid AND name = '쇼핑');
SET @fun    = (SELECT id FROM categories WHERE user_id = @uid AND name = '문화·여가');
SET @salary = (SELECT id FROM categories WHERE user_id = @uid AND name = '급여');
SET @allow  = (SELECT id FROM categories WHERE user_id = @uid AND name = '용돈');
SET @cash   = (SELECT id FROM payment_methods WHERE user_id = @uid AND name = '현금');
SET @card   = (SELECT id FROM payment_methods WHERE user_id = @uid AND name = '체크카드');
SET @bank   = (SELECT id FROM payment_methods WHERE user_id = @uid AND name = '주거래 계좌');

-- 이번 달 1일, 지난달 1일 ... 5달 전 1일
SET @m0 = CAST(DATE_TRUNC('MONTH', CURRENT_DATE) AS DATE);
SET @m1 = DATEADD('MONTH', -1, @m0);
SET @m2 = DATEADD('MONTH', -2, @m0);
SET @m3 = DATEADD('MONTH', -3, @m0);
SET @m4 = DATEADD('MONTH', -4, @m0);
SET @m5 = DATEADD('MONTH', -5, @m0);

-- 4) 거래 내역: 이번 달
INSERT INTO transactions (user_id, category_id, payment_method_id, type, amount, transaction_date, memo) VALUES
    (@uid, @allow,  @bank, 'INCOME',  500000, @m0,                     '이번 달 용돈'),
    (@uid, @salary, @bank, 'INCOME',  800000, DATEADD('DAY', 9, @m0),  '편의점 아르바이트'),
    (@uid, @house,  @bank, 'EXPENSE', 350000, DATEADD('DAY', 1, @m0),  '원룸 월세'),
    (@uid, @food,   @card, 'EXPENSE',  12000, @m0,                     '점심 김치찌개'),
    (@uid, @trans,  @card, 'EXPENSE',   1500, @m0,                     '지하철'),
    (@uid, @food,   @card, 'EXPENSE',   8500, DATEADD('DAY', 2, @m0),  '학식'),
    (@uid, @shop,   @card, 'EXPENSE',  48000, DATEADD('DAY', 3, @m0),  '겨울 장갑'),
    (@uid, @food,   @cash, 'EXPENSE',  23000, DATEADD('DAY', 5, @m0),  '친구랑 저녁'),
    (@uid, @trans,  @card, 'EXPENSE',  55000, DATEADD('DAY', 6, @m0),  '교통카드 충전'),
    (@uid, @fun,    @card, 'EXPENSE',  15000, DATEADD('DAY', 7, @m0),  '영화 관람'),
    (@uid, @food,   @card, 'EXPENSE',  42000, DATEADD('DAY', 10, @m0), '장보기'),
    (@uid, @shop,   @card, 'EXPENSE',  89000, DATEADD('DAY', 12, @m0), '전공 서적'),
    (@uid, @food,   @card, 'EXPENSE',   6500, DATEADD('DAY', 13, @m0), '카페'),
    (@uid, @fun,    @card, 'EXPENSE',  17000, DATEADD('DAY', 15, @m0), '구독 서비스'),
(@uid, @food,   @cash, 'EXPENSE',  31000, DATEADD('DAY', 17, @m0), '동아리 회식');

-- 5) 거래 내역: 지난 5개월 (통계 화면의 6개월 추이용)
INSERT INTO transactions (user_id, category_id, payment_method_id, type, amount, transaction_date, memo) VALUES
    (@uid, @allow,  @bank, 'INCOME',  500000, @m1,                     '용돈'),
    (@uid, @salary, @bank, 'INCOME',  750000, DATEADD('DAY', 9, @m1),  '아르바이트'),
    (@uid, @house,  @bank, 'EXPENSE', 350000, DATEADD('DAY', 1, @m1),  '월세'),
    (@uid, @food,   @card, 'EXPENSE', 210000, DATEADD('DAY', 14, @m1), '식비 합계'),
    (@uid, @shop,   @card, 'EXPENSE', 130000, DATEADD('DAY', 20, @m1), '옷'),
    (@uid, @allow,  @bank, 'INCOME',  500000, @m2,                     '용돈'),
    (@uid, @salary, @bank, 'INCOME',  700000, DATEADD('DAY', 9, @m2),  '아르바이트'),
    (@uid, @house,  @bank, 'EXPENSE', 350000, DATEADD('DAY', 1, @m2),  '월세'),
    (@uid, @food,   @card, 'EXPENSE', 190000, DATEADD('DAY', 14, @m2), '식비 합계'),
    (@uid, @fun,    @card, 'EXPENSE',  60000, DATEADD('DAY', 18, @m2), '공연'),
    (@uid, @allow,  @bank, 'INCOME',  500000, @m3,                     '용돈'),
    (@uid, @salary, @bank, 'INCOME',  650000, DATEADD('DAY', 9, @m3),  '아르바이트'),
    (@uid, @house,  @bank, 'EXPENSE', 350000, DATEADD('DAY', 1, @m3),  '월세'),
    (@uid, @food,   @card, 'EXPENSE', 240000, DATEADD('DAY', 14, @m3), '식비 합계'),
    (@uid, @trans,  @card, 'EXPENSE',  55000, DATEADD('DAY', 5, @m3),  '교통카드 충전'),
    (@uid, @allow,  @bank, 'INCOME',  500000, @m4,                     '용돈'),
    (@uid, @salary, @bank, 'INCOME',  800000, DATEADD('DAY', 9, @m4),  '아르바이트'),
    (@uid, @house,  @bank, 'EXPENSE', 350000, DATEADD('DAY', 1, @m4),  '월세'),
    (@uid, @food,   @card, 'EXPENSE', 200000, DATEADD('DAY', 14, @m4), '식비 합계'),
    (@uid, @shop,   @card, 'EXPENSE', 250000, DATEADD('DAY', 22, @m4), '노트북 가방'),
    (@uid, @allow,  @bank, 'INCOME',  500000, @m5,                     '용돈'),
    (@uid, @salary, @bank, 'INCOME',  600000, DATEADD('DAY', 9, @m5),  '아르바이트'),
    (@uid, @house,  @bank, 'EXPENSE', 350000, DATEADD('DAY', 1, @m5),  '월세'),
    (@uid, @food,   @card, 'EXPENSE', 180000, DATEADD('DAY', 14, @m5), '식비 합계');

-- 6) 이번 달 예산 85만 원 (이번 달 지출 698,500원 → 사용률 약 82%로 '주의' 표시)
INSERT INTO budgets (user_id, budget_month, target_amount)
VALUES (@uid, FORMATDATETIME(@m0, 'yyyy-MM'), 850000);