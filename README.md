# 메타몬 스프링 벡엔드 (고도화)

# MetaMon PMF

멀티모달 광고 행동 분석 및 자동 광고 개선 시스템

## 프로젝트 소개

- 판매할 상품 또는 판매중인 상품을 등록하고 AI 광고 이미지를 활용하여 쉽게 메타 광고를 등록 합니다
- 등록된 광고 데이터는 지정된 주기마다 자동으로 성과를 분석하여 광고 성과를 자동으로 개선 합니다

## 기술 스택

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-green)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)

- Java 25
- Spring Boot
- MySQL
- Redis
- RabbitMQ
- Docker

## 프로젝트 구조

```text
metamon/
├── api/
├── api-admin/
├── db/
├── build.gradle
└── settings.gradle
```

## 주요 기능 (api)
- 워크 스페이스 생성 및 관리
- 팀원 초대
- 상품 등록 및 관리
- 메타 광고 등록 및 관리
- 네이버 자사몰 등록 및 관리
- 에러 메일 발송

## 주요 기능 (api-admin)
- 대시보드 조회
- 어드민 관리
- 회원 관리
- 광고 데이터 관리 (배치 처리)
- 네이버 자사몰 데이터 관리(배치 처리)

## 실행 방법

## 프로젝트 설정 및 배포

### 1. GitHub 저장소 Fork

원본 저장소의 `Fork` 버튼을 클릭하여 자신의 GitHub 계정에 저장소를 생성합니다.

### 2. 프로젝트 Clone

Fork한 자신의 저장소를 로컬 환경에 복제합니다.

```bash
git clone https://github.com/SenD9940/metamon-backend.git
cd metamon
```

### 3. GitHub Actions 환경 변수 등록

Fork한 저장소에서 아래 메뉴로 이동합니다.

`Settings → Secrets and variables → Actions`

- **Secrets** — 비밀번호, API Key, Access Token 등 민감 정보 등록
- **Variables** — 서버 주소, 포트 등 일반 환경 변수 등록

필요한 항목은 `.github/workflows/` 디렉터리의 워크플로 파일을 참고합니다.

### 4. GitHub Actions 활성화

저장소의 `Actions` 탭에서 워크플로 실행을 활성화합니다.

### 5. 변경사항 Push

```bash
git add .
git commit -m "Configure deployment"
git push origin main
```

Push 완료 후 GitHub Actions 탭에서 빌드 및 배포 진행 상태를 확인합니다.

## 환경 변수

| 변수명 | 설명 |
| --- | --- |
| OPENAI_API_KEY | 스튜디오 이미지 생성과 Meta 광고 설정을 위한 OpenAI API 키. 로컬 프로필의 `open-ai.secret-key`도 사용할 수 있습니다. |
| OPENAI_IMAGE_MODEL | 이미지 모델. 기본값은 `gpt-image-2.6-flare` |
| OPENAI_AD_PLANNER_MODEL | Meta 광고 설정용 모델. 기본값은 `gpt-6.2-sol` |
| META_APP_ID | Meta 개발자 앱 ID |
| META_APP_SECRET | Meta 앱 시크릿 |
| META_REDIRECT_URI | Meta에 등록한 콜백 주소. 예시는 `https://api.example.com/api/oauth/facebook/callback` |
| META_LOGIN_CONFIG_ID | Facebook Login for Business 사용자 액세스 토큰 설정 ID. 미설정 시 `ads_read`, `ads_management`, `pages_show_list`, `pages_read_engagement`를 OAuth에서 직접 요청 |
| META_GRAPH_VERSION | Graph API 버전. 기본값은 `v27.0` |
| META_AD_TARGET_COUNTRIES | AI가 선택할 수 있는 타깃 국가 코드 목록. 쉼표로 구분하며 기본값은 `KR` |
| DB_HOST | 데이터베이스 호스트 |
| DB_PASSWORD | 데이터베이스 비밀번호 |
| DB_PORT | 데이터베이스 포트 |
| REDIS_HOST | Redis 호스트 |
| REDIS_PORT | Redis Port |


## API 문서

- Swagger UI: `/swagger-ui/index.html`
- [사용자·관리자 화면별 API](docs/workspace-api.md)

### 데이터베이스 변경

기존 MySQL 스키마에 [워크스페이스 기능 마이그레이션](db/migration/20261207_workspace_features.sql)을 한 번 적용하고 API 서버를 실행합니다. 서버는 기존 Hibernate `ddl-auto: validate` 설정을 사용합니다. 이어서 [이미지 저장 마이그레이션](db/migration/20261207_studio_images.sql)을 한 번 적용합니다. 이미 워크스페이스 마이그레이션을 적용한 DB는 이미지 저장 마이그레이션부터 실행합니다. 실제 Meta 연동을 위해 [Meta OAuth 마이그레이션](db/migration/20261207_meta_ads.sql)도 한 번 적용합니다. 광고 게시와 자동 교체에는 앞선 마이그레이션을 적용한 뒤 [Meta 광고 자동화 마이그레이션](db/migration/20261207_meta_ad_automation.sql)을 적용합니다. 제품 사진 참조를 사용하려면 [제품 이미지 마이그레이션](db/migration/20261207_studio_product_images.sql)을 적용합니다. 네이버 스마트스토어에는 [인증 마이그레이션](db/migration/20261207_naver_commerce.sql)과 [커머스API 계정 연결 절차](docs/workspace-api.md#네이버-스마트스토어-판매자-계정-연결)를 적용합니다. Threads에는 [인증 마이그레이션](db/migration/20261207_threads_oauth.sql)과 [Threads 앱 설정 절차](docs/workspace-api.md#threads-계정-연결)를 적용합니다.

### 통합 테스트

프로젝트 루트에서 `./gradlew :api:test` (Windows는 `.\gradlew.bat :api:test`)를 실행합니다. 테스트는 임시 H2 DB를 사용합니다.

## 개발자

- 조우빈 (주식회사 오리넌 개발 팀장)
