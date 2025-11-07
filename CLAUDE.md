# 프로젝트 개발 가이드

## 프로젝트 개요

### 목적
- 20~30대 여성을 대상으로 화사한 최신 트렌드 UI를 통해 구매욕구를 충족시켜 매출 극대화 되는 쇼핑몰 제작
- https://plateer.atlassian.net/wiki/spaces/E1/pages/871268360/MCP 해당페이지 요구사항도 충족

### 범위
- 회원 관리 (회원가입, 로그인)
- 메인 전시 페이지 관리
- 장바구니 기능
- 주문서
- PG 인증 결제 연동
- 주문 생성 처리
- 주문 완료
- 주문상세
- 주문취소

---

## 기술 스택 및 버전

- **Frontend**: Next.js 14.2.x, React 18.3.x
- **Backend**: Spring Boot 3.3.1, Java 21
- **Database**: PostgreSQL
- **ORM**: MyBatis

---

## 프로젝트 구조

### Frontend (FO)
- 최초 구조 하위에는 업무 패키지를 생성하고 개발

```
fo/
├── src/
│   ├── app/              # Next.js App Router 페이지
│   ├── components/       # React 컴포넌트
│   ├── lib/             # API 클라이언트, 유틸리티
│   └── types/           # TypeScript 타입 정의
```

### Backend (API)
```
api/src/main/java/com/api/app/
├── controller/          # REST API 컨트롤러
├── service/            # 비즈니스 로직
├── repository/         # MyBatis Mapper 인터페이스
├── entity/             # 데이터베이스 엔티티
├── dto/                # 요청/응답 DTO
│   ├── request/
│   └── response/
├── emum/               # 공통 코드 Enum (중요!)
├── common/             # 공통 유틸리티, 보안, 예외 처리
└── aop/                # AOP (시스템 컬럼 자동 세팅 등)
└── util/               # 공용 유틸리티
```

### MyBatis Mapper XML
```
api/src/main/resources/mapper/
├── member/             # 회원 관련 쿼리
├── goods/              # 상품 관련 쿼리
├── order/              # 주문 관련 쿼리
├── basket/             # 장바구니 관련 쿼리
└── point/              # 포인트 관련 쿼리
└── payment/            # 결제 관련 쿼리
```

---

## 개발 가이드 문서

각 영역별 상세 가이드는 아래 파일을 참조하세요. 
**해당 영역의 작업이 처음 언급될 때 한 번만 읽고, 이후에는 처음 읽은 내용을 기반으로 작업합니다.**

### Frontend (FO)
- 경로: `/docs/guide/fo-guide.md`
- Next.js, React 개발 시 반드시 준수

### Backend (API)
- 경로: `/docs/guide/api-guide.md`
- Spring Boot API 개발 시 반드시 준수
- **MyBatis XML 매퍼에서 SQL 작성 시에는 Database 가이드도 함께 참조**

### Database (SQL)
- 경로: `/docs/guide/sql-guide.md`
- PostgreSQL 쿼리 작성 시 반드시 준수
- **MyBatis XML 매퍼의 SQL 작성 시에도 반드시 준수**

---

## 작업 방식

1. **`/docs/task/TASK_LIST.md` 순서대로 진행**
    - 각 Iteration 단위로 Task를 수행한다.
    - 완료된 항목은 체크(`[x]`) 표시로 항목 하나하나가 완료될 때마다 TASK_LIST.md를 업데이트한다.
    - `/docs/task/PROGRESS_SUMMARY.md` 생성 후 프로젝트 진행 현황을 작성한다.
    - 새 Iteration은 이전 Iteration의 완료를 전제로 진행한다.

2. **가이드 문서 확인**
    - Frontend :  `/docs/guide/fo-guide.md` 읽기 (최초 1회)
    - Backend 작업 : `/docs/guide/api-guide.md` 읽기 (최초 1회)
    - Database 작업 또는 MyBatis 쿼리 작성 : `/docs/guide/sql-guide.md` 읽기 (최초 1회)
    - Backend 작업 중 MyBatis XML 작성 시 : 두 가이드 모두 참조 (API 가이드 + Database 가이드)
    - 이후 동일 영역 작업은 처음 읽은 가이드를 기반으로 진행

3. 업무에서 자주 사용하는 그룹 코드 정보들은 ** 모두 DB 에서 공통 그룹 코드로 등록하여 관리합니다.**
4. 자주 사용하는 공통 그룹 코드는 사용할 때마다 DB에서 조회해서 사용하는 것이 아닌 **JAVA에서는 Enum, Next.js에서는 불변 객체로 관리합니다.**
5. **docs 경로 내부의 *-guide.md 문서가 main CLAUDE.md 파일에 있는 것처럼 취급합니다.**

---

## 공통 코드 (Enum)

**위치**: `@api/src/main/java/com/api/app/emum/`

모든 공통 코드는 Enum으로 관리됩니다. **절대 하드코딩하지 마세요!**

### 주요 공통 코드 Enum

| Enum 파일 | 설명 | 예시                                  |
|-----------|------|-------------------------------------|
| `MEM001.java` | 회원 상태 코드 | 001:활성, 002:휴면, 003:탈퇴              |
| `MEM002.java` | 포인트 거래 구분 코드 | 001:사용, 002:취소                      |
| `MEM003.java` | 포인트 거래 사유 코드 | 001:구매적립, 002:구매사용, etc.            |
| `PRD001.java` | 상품 상태 코드 | 001:판매중, 002:판매중단, 003:품절           |
| `ORD001.java` | 주문 유형 코드 | 001:주문, 002:취소                      |
| `ORD002.java` | 주문 상태 코드 | 001:주문접수, 007:취소완료, etc.            |
| `DLV001.java` | 배송 유형 코드 | 001:일반배송, 002:반품배송                  |
| `PAY001.java` | 결제 구분 코드 | 001:인증요청, 002:승인요청, etc.            |
| `PAY002.java` | 결제 방식 코드 | 001:카드, 002:포인트                     |
| `PAY003.java` | 결제 상태 코드 | 001:결제대기, 002:결제완료, etc.            |
| `PAY004.java` | 결제 로그 코드 | 001: 결제, 002: 승인, 003: 망취소, 004: 취소 |
| `PAY005.java` | PG사 코드 | 001:이니시스, 002:나이스                   |

### Enum 사용 방법
```java
// 코드 값으로 찾기
PAY002 payWay = PAY002.findByCode("001");  // 카드

// 코드 값 가져오기
String code = PAY002.CREDIT_CARD.getCode();  // "001"

// 설명 가져오기
String desc = PAY002.CREDIT_CARD.getDescription();  // "신용카드"

// 참조 값 가져오기 (가중치, 만료일 등 추가 정보)
Integer weight = PAY005.INICIS.getReferenceValue1();  // PG 가중치
```

---

## 주의사항

1. **진행 중 모호한 부분이나 프로세스 선택 사항 발견 시**
    - 바로 코드를 작성하지 말고, 개발을 **일시 중단하고 질문한다.**
    - 질문 시에는 명확히 문서 위치 또는 API명을 지칭한다.

    > 예: “화면명세의 주문서 화면에서 결제수단 선택 이벤트 동작이 정의되어 있지 않은데, 카드/포인트 병행 허용인가요?”

2. 각 가이드는 해당 영역의 코딩 컨벤션과 필수 규칙을 담고 있으므로 반드시 준수
3. **MyBatis XML 매퍼 작성 시**: Java 코드는 API 가이드, SQL 쿼리는 Database 가이드 준수
4. 가이드에 없는 내용은 일반적인 Best Practice 적용
5. 가이드 내용과 충돌 시 가이드 우선
6. 회원정보는 반드시 UTIL 클래스를 생성하여 찾는다.
    - FO <-> API간, API layer간 파라미터 이동금지
