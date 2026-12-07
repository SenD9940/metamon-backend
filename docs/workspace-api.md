# 화면별 백엔드 API

응답은 기존 `{ result, body }` 형식과 `snake_case`를 사용합니다. 보호 API에는 `Authorization: Bearer <access_token>`을 보내세요. 페이지 조회는 0부터 시작하는 `page`와 `size`를 사용합니다. 요청 모델은 Swagger UI의 `/swagger-ui/index.html`에서 확인할 수 있습니다.

## 계정과 워크스페이스

| 화면 | API | 입력 및 동작 |
| --- | --- | --- |
| 가입, 로그인 | `POST /open-api/users/register`, `POST /open-api/users/login` | 로그인 응답에 `access_token`, `refresh_token` 포함 |
| 세션 갱신, 로그아웃 | `GET /open-api/tokens/refresh`, `POST /open-api/tokens/logout` | Authorization 헤더에 refresh token 사용. 로그아웃 후 클라이언트에서 토큰을 제거합니다. |
| 프로필 | `GET /api/users/me`, `PUT /api/users/me` | 수정 필드는 `name` |
| 알림 설정 | `GET /api/users/me/preferences`, `PUT /api/users/me/preferences` | `email_updates`, `weekly_digest` |
| 워크스페이스 | `GET /api/workspaces`, `POST /api/workspaces/register`, `GET /api/workspaces/{id}` | 생성 시 `name`. 응답의 `owner_id`, `role`, `pass_status`로 화면 상태 표시 |
| 멤버 | `GET /api/workspace-members?workspaceId={id}`, `PUT /api/workspace-members/kick`, `PUT /api/workspace-members/leave` | 멤버 변경 본문은 `workspace_id`, `user_id` |
| 초대 | `GET /api/workspace-invitations?workspaceId={id}`, `POST /api/workspace-invitations`, `DELETE /api/workspace-invitations/{invitationId}` | 발송은 `workspace_id`, `email`. 기존 `POST /api/workspace-invitations/invite`도 지원 |
| 초대 수락 | `GET /api/workspace-invitations/received`, `PUT /api/workspace-invitations/{invitationId}/accept`, `POST /open-api/workspace-invitations/accept` | 메일의 UUID는 공개 수락 API에 `uuid`로 전달합니다. 신규 사용자는 초대받은 이메일로 가입한 뒤 메일 링크를 수락합니다. |
| 활동 | `GET /api/workspaces/{id}/activity` | 선택 필터 `kind` |
| 이용권 | `GET /api/workspaces/{id}/payments`, `POST /api/workspaces/{id}/payments/test` | `method`는 `CARD`, `TRANSFER`. 소유자가 테스트 결제를 요청하면 49,500원, 1개월 이용권으로 기록됩니다. |
| 지원 문의 | `GET /api/workspaces/{id}/tickets`, `POST /api/workspaces/{id}/tickets` | `title`, `message`, `category` (`PLATFORM`, `BILLING`, `WORKSPACE`, `OTHER`) |
| 소재 스튜디오 | `GET /api/workspaces/{id}/drafts`, `POST /api/workspaces/{id}/drafts/preview`, `POST /api/workspaces/{id}/drafts`, `GET /api/workspaces/{id}/drafts/images/{imageId}` | 미리보기는 `product`, `description`, `format` (`SQUARE`, `VERTICAL`, `HORIZONTAL`). 응답의 `title`, `format`, `copy`, `image_id`를 저장 API에 보냅니다. 이미지 조회는 인증된 JPEG 응답을 반환합니다. |

테스트 결제는 개발 서버에서 `METAMON_BILLING_TEST_ENABLED=true`로 활성화합니다. 이용권 상태는 `PENDING`, `ACTIVE`, `EXPIRED`입니다. 이메일 초대 링크는 프론트엔드의 `/accept?uuid=…`에서 처리합니다. `frontend.base-url`에는 프론트엔드 주소를 지정합니다.

## 플랫폼

모든 경로의 앞부분은 `/api/workspaces/{id}/platforms`입니다. 경로와 필터의 플랫폼 값은 `META`, `THREADS`, `NAVER`, `IMWEB`, `COUPANG`입니다.

| 화면 | API | 입력 및 동작 |
| --- | --- | --- |
| 연결 | `GET /api/workspaces/{id}/platforms`, `PUT /{platform}/connection`, `DELETE /{platform}/connection` | 연결 본문은 `account`. 최초 연결 시 샘플 데이터를 저장합니다. |
| 목록과 지표 | `GET /{platform}/records`, `GET /totals` | 목록 필터는 `kind`, `search`. 지표 필터는 `platform`. |
| Threads 작성 | `POST /threads/mock-posts` | `content`를 목업 발행 내역에 저장 |
| Meta 캠페인 | `POST /meta/campaigns` | `name`, `objective` |
| Meta 광고 세트 | `POST /meta/ad-sets` | `name`, `campaign_id`, `daily_budget`, `placement`. 선택 필드는 `region`, `start_date`, `end_date`. |
| Meta 광고 | `POST /meta/ads` | 공통 필드는 `name`, `headline`, `content`. 실제 Meta 연결에서 캠페인·광고 세트 없이 초안을 만들려면 `destination_url`이 필요합니다. 목업 연결은 `ad_set_id`가 필요합니다. 저장된 스튜디오 소재를 쓰려면 `creative_draft_id`를 넣습니다. |

Meta는 OAuth로 연결한 광고 계정의 캠페인, 광고 세트, 광고 및 최근 30일 지출을 조회합니다. 워크스페이스 소유자가 연결하거나 해제하며, 참여 멤버가 광고 데이터를 조회할 수 있습니다. Meta 광고 초안은 워크스페이스에서 저장합니다. Threads와 스토어 연결 및 데이터는 목업입니다.

### 실제 Meta 광고 계정 연결

1. Meta 앱에서 Marketing API와 Facebook Login을 설정합니다. Facebook Login for Business를 사용한다면 `ads_read`, `ads_management`, `pages_show_list`, `pages_read_engagement`가 포함된 **사용자 액세스 토큰** 설정의 ID를 준비합니다.
2. 앱 설정의 Valid OAuth Redirect URIs에 백엔드 `/api/oauth/facebook/callback`의 공개 주소를 정확하게 등록하고, 백엔드 `META_REDIRECT_URI`에도 같은 주소를 지정합니다. `frontend.base-url`은 사용자가 접속하는 프론트엔드 주소입니다.
3. 백엔드에 `META_APP_ID`, `META_APP_SECRET`, 선택적으로 `META_LOGIN_CONFIG_ID`를 설정하고 [Meta OAuth 마이그레이션](../db/migration/20261207_meta_ads.sql)을 적용합니다.
4. 활성 이용권이 있는 워크스페이스의 소유자가 **Meta 계정 연결**을 누르고 Meta 로그인 후 광고 계정을 선택합니다. 앱 역할 외 이용자에게 제공할 때는 Meta 앱 검토와 필요한 권한의 승인 상태를 확인합니다.

로컬 기본 주소는 백엔드 `http://localhost:8780`, 프론트엔드 `http://localhost:8700`입니다. 기존 로컬 프로필의 `meta.app-id`, `meta.app-secret`, `meta.redirect-uri`, `meta.api-version`도 사용할 수 있습니다. 로컬 프로필에서 기존 콜백 경로를 사용한다면 Meta 앱에 `http://localhost:8780/open-api/v1/meta/callback`을 등록합니다. 기본 콜백 경로는 `/api/oauth/facebook/callback`입니다.

콜백은 로그인한 소유자와 일회용 상태를 확인하는 API에서 교환됩니다. 토큰은 암호화해 서버에 저장합니다. 연결 해제는 워크스페이스에 저장된 인증을 제거합니다. 액세스 토큰이 만료되거나 권한이 취소되면 소유자가 다시 연결합니다.

| API | 용도 |
| --- | --- |
| `POST /meta/oauth/start` | 워크스페이스에 연결할 Meta 인증 URL 발급 |
| `POST /meta/oauth/exchange` | `state`와 `code`로 가능한 광고 계정 조회 |
| `POST /meta/oauth/account` | `flow_id`와 `account_id`로 계정 선택 |
| `GET /meta/marketing/ads` | `kind=CAMPAIGN\|AD_SET\|AD`, `after` 커서로 실제 광고 목록 조회 |
| `GET /meta/marketing/spend` | 최근 30일 지출과 광고 계정 통화 조회 |

### AI 광고 게시 및 자동 교체

[Meta 광고 자동화 마이그레이션](../db/migration/20261207_meta_ad_automation.sql)을 적용한 뒤 백엔드에 `OPENAI_API_KEY`를 설정합니다. 조회 권한으로 기존에 연결했다면 워크스페이스 소유자가 Meta 계정을 다시 연결해 게시 권한을 승인합니다. Facebook 페이지가 여러 개면 게시에 사용할 페이지를 선택합니다.

Meta에서 광고 초안에 상품 소개와 랜딩 페이지를 저장하고 연결된 광고 계정의 통화로 일 예산을 입력합니다. AI는 웹사이트 트래픽 캠페인에 사용할 최적화 목표, 타깃 국가, 노출 위치, 버튼, 광고 카피를 선택합니다. 국가 후보는 `META_AD_TARGET_COUNTRIES`로 설정합니다. 스튜디오 이미지를 연결하지 않으면 첫 이미지도 생성합니다.

백엔드가 실행 중이면 매일 오전 1시(한국 시간)에 이 앱에서 게시했고 Meta에서 활성 상태인 광고의 최근 7일 성과를 조회합니다. 활성화 후 7일이 지났고, 노출 1,000회 이상, 지출 발생, 링크 클릭률 0.8% 미만이면 새 이미지를 만들어 같은 광고 세트에 제출합니다. Meta에서 새 광고의 상태가 활성으로 확인되면 이전 광고를 일시 정지합니다.

| API | 용도 |
| --- | --- |
| `GET /meta/publishing/pages` | 소유자가 광고를 게시할 수 있는 Facebook 페이지 조회 |
| `POST /meta/publishing` | `draft_id`, `daily_budget`, `page_id`로 AI 게시 요청 |
| `GET /meta/publishing` | 게시·교체 상태와 최근 성과 조회 |

### 스튜디오 이미지 생성

백엔드의 `OPENAI_API_KEY`를 설정하면 `/drafts/preview`가 OpenAI Images API를 호출합니다. 기본 모델은 `gpt-image-2.6-flare`이며 `OPENAI_IMAGE_MODEL`로 지정할 수 있습니다. 생성된 JPEG는 30분간 생성자에게 제공됩니다. 초안에 저장하면 워크스페이스 멤버가 이미지를 조회하고 다운로드할 수 있습니다. 기존 텍스트 초안도 계속 조회됩니다.

## 관리자

`ADMIN` 계정으로 동일한 API 서버의 `/api/admin` 경로를 사용합니다.

| 화면 | API |
| --- | --- |
| 대시보드 및 활동 | `GET /dashboard?days=7`, `GET /activity` |
| 회원 | `GET /users`, `GET /users/{id}`, `PUT /users/{id}` |
| 운영 데이터 | `GET /workspaces`, `GET /team`, `GET /invitations`, `GET /connections`, `GET /records`, `GET /payments`, `GET /drafts`, `GET /tickets` |
| 문의 답변 | `PUT /tickets/{id}/answer` |
| 관리자 설정 | `GET /settings`, `PUT /settings` |

운영 데이터는 `workspaceId`로 필터링할 수 있습니다. 회원 검색의 `search`는 이름 일부 또는 가입 시 사용한 전체 이메일을 받습니다. 회원 수정 본문은 `role`, `status`입니다. 관리자 설정 본문은 `show_recent_activity`, `page_size`이며 페이지 크기는 5, 8, 15 중 하나입니다.
