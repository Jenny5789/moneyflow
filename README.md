<div align="center">

# MoneyFlow  _  개인 소비·예산 관리 가계부

Spring Boot · MyBatis · Thymeleaf · Chart.js로 만든 **가계부 웹 애플리케이션**

<br>

<img src="docs/readme/dashboard.png" alt="MoneyFlow 대시보드" width="88%">

<br>

`Java 17` · `Spring Boot 4` · `MyBatis` · `Thymeleaf` · `Vanilla JS` · `Chart.js` · `H2 / MySQL 8` · `Docker`

</div>

---

## 1. 프로젝트 개요

수입·지출을 기록하고, 이번 달 예산 사용률과 카테고리별 소비 흐름을 한눈에 보여 주는 개인 가계부 웹 서비스

- **배경**: 지출을 기록해도 "이번 달에 어디에 얼마나 썼는지", "예산을 얼마나 남겼는지"를 바로 알기 어려움
- **목표**: 입력은 빠르게(어느 화면에서든 거래 등록), 확인은 한눈에(대시보드 · 캘린더 · 차트)
- **기능**
  - 거래 등록·수정·삭제, 날짜별 목록, 조건 검색 (종류 · 카테고리 · 결제수단 · 메모)
  - 월별 예산과 사용률 표시 (80% 이상 `주의`, 100% 초과 `초과`)
  - 월간 캘린더, 카테고리별 비중 도넛 차트, 최근 6개월 수입·지출 막대 차트
  - 카테고리 · 결제수단 · 예산 관리

<details>
<summary><b>용어 풀이</b></summary>

<br>

| 용어 | 뜻 |
|---|---|
| 거래 | 수입(INCOME) 또는 지출(EXPENSE) 한 건. 금액 · 날짜 · 카테고리 · 결제수단 · 메모로 구성 |
| 카테고리 | 거래의 분류(식비, 교통, 급여 …). 수입용과 지출용이 따로 있고 색상을 가짐 |
| 미분류 | 카테고리를 삭제한 거래. 거래는 지우지 않고 카테고리만 비워 둠 |
| 결제수단 | 현금 · 체크카드 · 신용카드 · 계좌. 삭제 대신 `사용` 해제로 숨김 |
| 기준 월 | 상단 바의 `‹ 2026년 12월 ›`. 모든 화면이 같은 달을 보도록 브라우저에 저장 |
| 예산 사용률 | 이번 달 총지출 ÷ 월 예산 × 100 |
| 프로필 | 실행 환경 설정 묶음. `h2`(기본, 메모리 DB)와 `mysql`(Docker MySQL) |

</details>

---

## 2. 주요 화면

<table>
<tr>
<td width="50%" valign="top">
<img src="docs/readme/login.png" alt="로그인" width="100%">
<p align="center"><b>로그인</b><br>회원가입 시 기본 카테고리 9개 · 결제수단(현금, 카드) 자동 생성</p>
</td>
<td width="50%" valign="top">
<img src="docs/readme/dashboard.png" alt="대시보드" width="100%">
<p align="center"><b>대시보드</b><br>총수입 · 총지출 · 순수익 · 예산 사용률, 카테고리별 지출, 최근 거래 5건</p>
</td>
</tr>
<tr>
<td width="50%" valign="top">
<img src="docs/readme/transactions.png" alt="거래 내역" width="100%">
<p align="center"><b>거래 내역</b><br>날짜별 묶음 목록, 종류 · 카테고리 · 결제수단 · 메모 검색, 페이지 이동</p>
</td>
<td width="50%" valign="top">
<img src="docs/readme/tx_modal.png" alt="거래 등록 창" width="100%">
<p align="center"><b>거래 등록 · 수정</b><br>모든 화면 상단의 <code>+ 내역 추가</code>로 열리는 공통 입력 창</p>
</td>
</tr>
<tr>
<td width="50%" valign="top">
<img src="docs/readme/calendar.png" alt="캘린더" width="100%">
<p align="center"><b>캘린더</b><br>날짜별 수입 · 지출 합계, 날짜를 누르면 그날 거래 상세</p>
</td>
<td width="50%" valign="top">
<img src="docs/readme/statistics.png" alt="통계 분석" width="100%">
<p align="center"><b>통계 분석</b><br>카테고리별 비중 · 순위, 최근 6개월 수입 · 지출 추이</p>
</td>
</tr>
</table>

---

## 3. 서비스 구조

```mermaid
flowchart LR
    U[브라우저<br>Thymeleaf 화면 + JS] -->|페이지 요청| P[PageController]
    U -->|fetch · JSON| A[REST API Controller<br>/api/**]
    I[LoginCheckInterceptor<br>세션 로그인 확인] -.-> P
    I -.-> A
    A --> S["Service<br>소유자 검사 · 계산"]
    S --> M[MyBatis Mapper<br>XML SQL]
    M --> D[(H2 메모리 DB<br>또는 MySQL 8)]
```

- 화면 구성: Thymeleaf가 화면 틀(레이아웃 · 메뉴 · 입력 창)을 만들고, JavaScript가 REST API(`/api/**`)로 데이터를 조회해 표시
- API 응답: `{ success, data, message }` 형식 통일 (`ApiResponse`), 오류도 `GlobalExceptionHandler`에서 같은 형식으로 변환
- 로그인: 세션 방식, 비밀번호는 BCrypt 해시로 저장
- 권한 검사: 다른 회원의 데이터 id로 조회 · 수정 · 삭제하지 못하도록 Service에서 소유자 확인 (`getOwned`)

### 3-1. DB 관계도

```mermaid
erDiagram
    users ||--o{ categories : "가짐"
    users ||--o{ payment_methods : "가짐"
    users ||--o{ transactions : "기록"
    users ||--o{ budgets : "설정"
    categories |o--o{ transactions : "분류"
    payment_methods |o--o{ transactions : "결제"

    users {
        BIGINT id PK
        VARCHAR email UK
        VARCHAR password "BCrypt"
        VARCHAR nickname
    }
    categories {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR name
        VARCHAR type "INCOME / EXPENSE"
        VARCHAR color_code
    }
    payment_methods {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR name
        VARCHAR type "CASH / CHECK_CARD / CREDIT_CARD / ACCOUNT"
        BOOLEAN active
    }
    transactions {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT category_id FK "NULL = 미분류"
        BIGINT payment_method_id FK
        VARCHAR type
        BIGINT amount "원 단위 정수, 0보다 큼"
        DATE transaction_date
        VARCHAR memo
    }
    budgets {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR budget_month "YYYY-MM"
        BIGINT target_amount
    }
```

- 회원 삭제 시 카테고리 · 결제수단 · 거래 · 예산 모두 삭제 (`ON DELETE CASCADE`)
- 카테고리 · 결제수단 삭제 시 거래는 남기고 해당 칸만 `NULL` (`ON DELETE SET NULL`), 화면에는 `미분류`로 표시
- 금액은 소수점 오차가 없도록 `BIGINT` 원 단위 정수로 저장
- 예산은 회원 1명당 같은 달에 1개 (`UNIQUE (user_id, budget_month)`)
- 월별 조회를 빠르게 하려고 `transactions (user_id, transaction_date)` 인덱스 사용
- 전체 정의: [src/main/resources/schema.sql](src/main/resources/schema.sql)

---

## 4. 처리 흐름

### 4-1. 거래 등록

```mermaid
sequenceDiagram
    participant U as 사용자
    participant F as 화면 (tx-modal.js)
    participant C as TransactionApiController
    participant S as TransactionService
    participant D as DB
    U->>F: + 내역 추가
    F->>C: GET /api/categories?type=EXPENSE, GET /api/payment-methods
    C-->>F: 카테고리 · 결제수단 목록 (드롭다운 채움)
    U->>F: 금액 · 날짜 · 카테고리 · 결제수단 · 메모 입력 후 저장
    F->>C: POST /api/transactions (금액은 쉼표 제거한 숫자)
    C->>C: @Valid 입력 검사
    C->>S: 등록 요청
    S->>D: 카테고리 · 결제수단 소유자 확인
    S->>D: INSERT transactions
    C-->>F: { success: true }
    F->>F: 'tx:saved' 이벤트 발생
    F-->>U: 현재 화면(대시보드 · 목록 · 캘린더 …)만 다시 불러오기, 새로고침 없음
```

- 화면들은 `tx:saved`(거래 저장)와 `ym:changed`(기준 월 변경) 이벤트를 듣고 자기 데이터만 다시 불러옴

---

## 5. 기능

### 5-1. 대시보드 · 예산

- 기준 월의 총수입 · 총지출 · 순수익 · 예산 사용률 카드
- 예산 상태: 사용률 80% 미만 `여유`, 80% 이상 `주의`, 100% 초과 `초과`. 막대는 100%까지만 표시
- 카테고리별 지출 도넛 차트, 최근 거래 5건

### 5-2. 거래 내역 · 캘린더

- 날짜별 묶음 목록과 날짜별 수입 · 지출 합계, 10건 단위 페이지 이동
- 메모 검색은 입력이 0.3초 멈추면 요청 (디바운스)
- 캘린더 날짜를 누르면 그날 거래 상세와 `+ 이날 내역 추가`

### 5-3. 통계

- 카테고리별 비중 · 순위 (지출 / 수입 전환), 카테고리가 지워진 거래는 `미분류` 한 묶음으로 집계
- 최근 6개월 수입 · 지출 추이, 거래가 없는 달은 0으로 채움

<details>
<summary><b>REST API 목록 보기</b></summary>
<br>

| 구분 | 메서드 · 주소 | 설명 |
|---|---|---|
| 회원 | `POST /api/auth/signup` | 회원가입 + 기본 카테고리 · 결제수단 생성 |
| | `POST /api/auth/login` · `POST /api/auth/logout` | 로그인(세션 저장) · 로그아웃 |
| | `GET /api/auth/me` | 로그인한 회원 정보 |
| 거래 | `GET /api/transactions?year&month&type&categoryId&paymentMethodId&keyword&page&size` | 조건 검색 · 페이지 |
| | `GET · PUT · DELETE /api/transactions/{id}`, `POST /api/transactions` | 조회 · 수정 · 삭제 · 등록 |
| 카테고리 | `GET /api/categories?type`, `POST`, `PUT · DELETE /api/categories/{id}` | 목록 · 추가 · 수정 · 삭제 |
| 결제수단 | `GET /api/payment-methods?activeOnly`, `POST`, `PUT /api/payment-methods/{id}` | 목록 · 추가 · 수정(사용 여부 포함) |
| 예산 | `GET /api/budgets?month=YYYY-MM`, `PUT /api/budgets` | 조회 · 저장(있으면 수정) |
| 통계 | `GET /api/statistics/summary?year&month` | 대시보드 요약 카드 |
| | `GET /api/statistics/calendar?year&month` | 날짜별 합계 |
| | `GET /api/statistics/categories?year&month&type` | 카테고리별 합계 · 비율 |
| | `GET /api/statistics/trends?year&month` | 최근 6개월 수입 · 지출 |

- 로그인 없이 허용: `/`, `/login`, `/signup`, `/api/auth/login`, `/api/auth/signup`, 정적 파일, `/h2-console`
- 로그인이 풀린 상태의 API 요청은 401, 화면은 로그인 페이지로 이동

</details>

---

## 6. 문제 해결

### 6-1. 기초 설정 화면의 목록 미표시

- **문제점**: 기초 설정 화면에서 카테고리 · 결제수단 목록이 보이지 않고 입력 칸만 표시
- **원인**: `settings.html`에 화면 동작 스크립트 `settings.js`를 불러오는 `<script>` 태그 누락
- **해결 방법**: 공통 `footer` 조각 아래에 `<script th:src="@{/js/settings.js}">` 추가
- **결과**: 카테고리(지출 · 수입 탭) · 결제수단 목록, 기준 월 예산 정상 표시

### 6-2. Docker MySQL 실행 오류

- **문제점**: `docker compose up` 실행 시 `services.services additional properties 'mysql' not allowed` 오류
- **원인**: `docker-compose.yml`에서 `services:` 아래에 `services:` · `volumes:`가 한 번 더 들여쓰기됨
- **해결 방법**: 최상위 `services:` · `volumes:` 구조로 들여쓰기 수정, `docker compose config`로 문법 검증

### 6-3. MySQL 포트 충돌

- **문제점**: PC에 설치된 MySQL 서비스(`MySQL80`)가 3306 포트를 사용 중이고, 실습 PC에 관리자 권한이 없어 서비스 중지 불가
- **해결 방법**: Docker MySQL을 호스트 3307 포트로 연결 (`"3307:3306"`), `application-mysql.yml` 접속 주소도 3307로 변경
- **결과**: 기존 MySQL80과 Docker MySQL을 함께 실행

---

## 7. 설치 및 실행

<details>
<summary><b>설치 및 실행 방법 보기</b></summary>
<br>

| 항목 | 내용 |
|---|---|
| JDK | 17 |
| 빌드 | Maven Wrapper (`mvnw`) |
| 기본 DB | H2 메모리 DB, 별도 설치 불필요. 서버를 켤 때마다 샘플 데이터 다시 생성 |
| 운영 DB | MySQL 8 (Docker), 서버를 재시작해도 데이터 유지 |

**H2로 실행 (기본)**

```bash
./mvnw spring-boot:run
```

- 접속: http://localhost:8080
- 데모 계정: `demo@moneyflow.com` / `password1234` (H2 샘플 데이터)
- H2 콘솔: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:demo2`)

**MySQL로 실행**

```bash
docker compose up -d                                          # MySQL 8 컨테이너 (호스트 포트 3307)
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

- IntelliJ: 실행 구성의 `활성화된 프로필`에 `mysql` 입력
- DB 계정은 환경 변수 `DB_USERNAME` · `DB_PASSWORD`로 바꿀 수 있음 (없으면 실습용 기본값)
- MySQL에는 샘플 데이터가 없으므로 회원가입부터 시작

</details>

---

## 8. 디렉터리 구성

```
moneyflow/
├── pom.xml
├── docker-compose.yml                MySQL 8 컨테이너 (호스트 포트 3307)
├── docs/readme/                      README 화면 캡처
└── src/main/
    ├── java/com/demo2/
    │   ├── controller/               화면 주소(PageController), REST API(api/)
    │   ├── service/                  업무 로직, 소유자 검사
    │   ├── mapper/                   MyBatis Mapper 인터페이스
    │   ├── domain/                   테이블 한 줄 = 클래스 하나
    │   ├── dto/                      요청 · 응답 · 통계 결과
    │   ├── config/                   로그인 확인 인터셉터, 웹 설정
    │   └── common/                   공통 응답 형식, 예외 처리, 세션 키
    └── resources/
        ├── mapper/                   SQL (XML)
        ├── templates/                Thymeleaf 화면, fragments/ 공통 조각
        ├── static/css · static/js    스타일, 화면별 스크립트
        ├── schema.sql                테이블 정의 (H2 · MySQL 공통)
        ├── data-h2.sql               H2 샘플 데이터
        ├── application.yml           공통 · H2 설정
        └── application-mysql.yml     MySQL 프로필 설정
```

---

<div align="center">

### MoneyFlow

**기록은 빠르게, 소비 흐름은 한눈에.**

</div>
