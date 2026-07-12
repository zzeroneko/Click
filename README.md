# Click - 의류 쇼핑몰 프로젝트

Spring Boot와 React로 만든 의류 쇼핑몰 웹 애플리케이션입니다.
회원가입부터 상품 조회, 장바구니, 주문/결제까지 사용자 흐름을 중심으로 구현했습니다.

## 기능

**사용자**

- 회원가입 / 로그인 (이메일 인증, 구글 소셜 로그인 지원)
- 상품 목록 조회 (성별, 카테고리별 필터), 상품 상세 (색상/사이즈 옵션, 재고 확인)
- 장바구니, 위시리스트
- 배송지 관리와 주문/결제 (PortOne V2 테스트 결제)
- 주문 내역 조회
- 상품 리뷰, QnA, 공지사항

**관리자 API**

- 상품 등록/수정, 이미지 업로드, 색상/사이즈 옵션 관리
- 주문 상태 관리, 세일(할인) 설정
- 공지사항 작성, QnA 답변
- 매출/판매 통계

관리자용 백엔드 API는 구현되어 있으며, 별도의 관리자 화면은 아직 연결하지 않았습니다.

## 기술 스택

- Backend: Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA, MySQL
- Frontend: React 19, Vite, React Router, axios
- 기타: OAuth2 (구글 로그인), JavaMail + FreeMarker (인증 메일), PortOne V2, Gradle

인증은 세션 기반이며 CSRF와 역할별 API 경계를 적용했습니다.
비밀번호는 BCrypt로 암호화합니다.
상품 이미지는 서버 로컬 디렉터리(`backend/uploads/`)에 저장하고 `/uploads/**` 경로로 서빙합니다.

## 프로젝트 구조

```
backend/    Spring Boot REST API
  └─ src/main/java/com/example/final_project/
      ├─ config/       Security, CORS, Mail, PortOne 설정
      ├─ controller/   사용자 API
      ├─ admin/        관리자 API
      ├─ entity/       JPA 엔티티
      ├─ repository/
      ├─ service/
      ├─ payment/      PortOne 결제 검증
      ├─ handler/      OAuth2 로그인 핸들러
      └─ security/

frontend/   React 사용자 페이지
  └─ src/
      ├─ api/          axios 인스턴스, Context Provider
      ├─ component/    공통 컴포넌트
      └─ page/         페이지 컴포넌트

docs/       DB 설계 노트
```

## 실행 방법

### Docker로 실행 (가장 간단)

Docker만 설치되어 있으면 명령 하나로 전체(MySQL + 백엔드 + 프론트엔드)가 실행됩니다.

```bash
docker compose up --build
```

빌드가 끝나면 http://localhost:5173 에서 확인할 수 있습니다.

> 구글 로그인과 인증 메일 발송은 실제 API 키가 필요해서 기본 상태에서는 동작하지 않습니다.
> 사용하려면 `docker-compose.yml`의 `SPRING_MAIL_*`, `..._GOOGLE_CLIENT_*` 값을 본인 키로 바꿔주세요.

관리자 계정 자동 생성이나 결제 모듈을 사용하려면 루트의 `.env.example`을 `.env`로 복사한 뒤 필요한 값을 설정하세요.
PortOne 테스트 결제는 `VITE_PORTONE_STORE_ID`, `VITE_PORTONE_CHANNEL_KEY`와 백엔드의 `PORTONE_API_SECRET`이 필요합니다.

### 직접 실행

Java 21, Node.js 18 이상, MySQL 8이 필요합니다.

#### 백엔드

설정 파일 두 개를 예시 파일에서 복사한 뒤 값을 채워주세요.

```bash
cd backend
cp src/main/resources/application.properties.example src/main/resources/application.properties
cp .env.example .env
```

- `application.properties`: DB 접속 정보, 구글 OAuth2 클라이언트 ID/시크릿
- `.env`: 메일 발송용 Gmail 계정(앱 비밀번호), 프론트엔드 URL, PortOne 서버 키

MySQL에 데이터베이스를 만들고 실행합니다.

```sql
CREATE DATABASE shopping_db;
```

```bash
./gradlew bootRun
```

테이블은 JPA가 자동 생성합니다. 관리자 계정이 필요하면 `.env`의 `ADMIN_USERNAME`, `ADMIN_PASSWORD`를 설정하세요.

#### 프론트엔드

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

http://localhost:5173 에서 확인할 수 있습니다.
개발 환경에서는 Vite 프록시가 `/api`, `/auth`, `/uploads` 요청을 백엔드(8080)로 넘겨줍니다.

## 확인 명령

백엔드 테스트:

```bash
cd backend
./gradlew test
```

프론트엔드 검사:

```bash
cd frontend
npm ci
npm test
npm run lint
npm run build
```

## 문서

- [DB 설계 노트](docs/db-design-notes.md)
