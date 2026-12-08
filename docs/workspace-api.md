# 화면별 백엔드 API

응답은 기존 `{ result, body }` 형식과 `snake_case`를 사용합니다. 보호 API에는 `Authorization: Bearer <access_token>`을 보내세요. 페이지 조회는 0부터 시작하는 `page`와 `size`를 사용합니다. 요청 모델은 Swagger UI의 `/swagger-ui/index.html`에서 확인할 수 있습니다.

## 계정과 워크스페이스

| 화면 | API | 입력 및 동작 |
| --- | --- | --- |
| 가입, 로그인 | `POST /open-api/users/register`, `POST /open-api/users/login` | 로그인 응답에 `access_token`, `refresh_token` 포함 |
| 세션 갱신, 로그아웃 | `GET /open-api/tokens/refresh`, `POST /open-api/tokens/logout` | Authorization 헤더에 refresh token 사용. 로그아웃 후 클라이언트에서 토큰을 제거합니다. |
| 프로필 | `GET /api/users/me`, `PUT /api/users/me` | 수정 필드는 `name` |
| 알림 설정 | `GET /api/users/me/preferences`, `PUT /api/users/me/preferences` | `email_updates`, `weekly_digest` |
| 워크스페이스 | `GET /api/workspaces`, `POST /api/workspaces/register`, `GET /api/workspaces/{id}` | 생성 시 `name`. 응답의 `owner_id`, `role`, `status`로 화면 상태 표시 |
| 멤버 | `GET /api/workspace-members?workspaceId={id}`, `PUT /api/workspace-members/kick`, `PUT /api/workspace-members/leave` | 멤버 변경 본문은 `workspace_id`, `user_id` |
| 초대 | `GET /api/workspace-invitations?workspaceId={id}`, `POST /api/workspace-invitations`, `DELETE /api/workspace-invitations/{invitationId}` | 발송은 `workspace_id`, `email`. 기존 `POST /api/workspace-invitations/invite`도 지원 |
| 초대 수락 | `GET /api/workspace-invitations/received`, `PUT /api/workspace-invitations/{invitationId}/accept`, `POST /open-api/workspace-invitations/accept` | 메일의 UUID는 공개 수락 API에 `uuid`로 전달합니다. 신규 사용자는 초대받은 이메일로 가입한 뒤 메일 링크를 수락합니다. |
| 활동 | `GET /api/workspaces/{id}/activity` | 선택 필터 `kind` |
| 지원 문의 | `GET /api/workspaces/{id}/tickets`, `POST /api/workspaces/{id}/tickets` | `title`, `message`, `category` (`PLATFORM`, `BILLING`, `WORKSPACE`, `OTHER`) |
| 소재 스튜디오 | `GET /api/workspaces/{id}/drafts`, `POST /api/workspaces/{id}/drafts/preview`, `POST /api/workspaces/{id}/drafts`, `GET /api/workspaces/{id}/drafts/images/{imageId}` | 미리보기는 `product`, `description`, `format` (`SQUARE`, `VERTICAL`, `HORIZONTAL`). 응답의 `title`, `format`, `copy`, `image_id`를 저장 API에 보냅니다. 이미지 조회는 인증된 JPEG 응답을 반환합니다. |

워크스페이스는 생성 직후 사용할 수 있습니다. 이메일 초대 링크는 프론트엔드의 `/accept?uuid=…`에서 처리합니다. `frontend.base-url`에는 프론트엔드 주소를 지정합니다.

## 플랫폼

모든 경로의 앞부분은 `/api/workspaces/{id}/platforms`입니다. 플랫폼 목록에는 Meta, Threads, 네이버 스마트스토어가 표시됩니다. 공통 연결·레코드 API는 `META`를 사용합니다. Threads와 스마트스토어는 각각 `/threads`와 `/naver` 전용 API를 사용합니다.

| 화면 | API | 입력 및 동작 |
| --- | --- | --- |
| 연결 | `GET /api/workspaces/{id}/platforms`, `PUT /{platform}/connection`, `DELETE /{platform}/connection` | 연결 본문은 `account`. 최초 연결 시 샘플 데이터를 저장합니다. |
| 목록과 지표 | `GET /{platform}/records`, `GET /totals` | 목록 필터는 `kind`, `search`. 지표 필터는 `platform`. |
| Meta 캠페인 | `POST /meta/campaigns` | `name`, `objective` |
| Meta 광고 세트 | `POST /meta/ad-sets` | `name`, `campaign_id`, `daily_budget`, `placement`. 선택 필드는 `region`, `start_date`, `end_date`. |
| Meta 광고 | `POST /meta/ads` | 공통 필드는 `name`, `headline`, `content`. 실제 Meta 연결에서 캠페인·광고 세트 없이 초안을 만들려면 `destination_url`이 필요합니다. 목업 연결은 `ad_set_id`가 필요합니다. 저장된 스튜디오 소재를 쓰려면 `creative_draft_id`를 넣습니다. |

Meta는 OAuth로 연결한 광고 계정의 캠페인, 광고 세트, 광고 및 최근 30일 지출을 조회합니다. 워크스페이스 소유자가 연결하거나 해제하며, 참여 멤버가 광고 데이터를 조회할 수 있습니다. Meta 광고 초안은 워크스페이스에서 저장합니다.

### Threads 계정 연결

Meta 개발자 앱에 **Access the Threads API** 사용 사례를 추가하고, 해당 사용 사례의 **Threads 앱 ID와 시크릿**을 `THREADS_APP_ID`, `THREADS_APP_SECRET`에 입력합니다. `threads_basic`, `threads_content_publish` 권한을 설정합니다. 운영 배포 전 [Threads 마이그레이션](../db/migration/20261207_threads_oauth.sql)을 한 번 적용합니다. 개발 모드에서는 Threads 테스터를 추가하고 해당 계정에서 초대를 수락한 뒤 테스트합니다. 일반 사용자에게 공개할 때는 필요한 권한의 앱 검토와 공개 상태를 확인합니다. [Meta Threads 앱 설정 가이드](https://developers.facebook.com/documentation/development/create-an-app/threads-use-case)

| Meta 앱 설정 | 운영 주소 |
| --- | --- |
| Redirect Callback URL | `https://www.metamon.ai.kr/api/oauth/threads/callback` |
| Uninstall Callback URL | `https://www.metamon.ai.kr/api/oauth/threads/deauthorize` |
| Data Deletion Requests URL | `https://www.metamon.ai.kr/api/oauth/threads/data-deletion` |

OAuth 리디렉션 URI는 앱 설정과 백엔드 `THREADS_REDIRECT_URI`에서 같은 값을 사용합니다. 로컬에서 실제 OAuth를 검증할 때는 Meta 앱에 등록한 HTTPS 호스트를 사용합니다. [인증 요청 규격](https://developers.facebook.com/documentation/threads/get-started/get-access-tokens-and-permissions)

| API | 입력 및 동작 |
| --- | --- |
| `POST /threads/oauth/start` | 소유자가 인증 URL과 일회용 `state`를 요청합니다. |
| `POST /threads/oauth/exchange` | 같은 소유자가 `state`, `code`를 보냅니다. 서버가 장기 토큰과 승인 계정을 확인한 뒤 연동합니다. |
| `GET /threads/posts` | 연결을 승인한 소유자만 조건 `after`, `size`로 게시글을 조회할 수 있습니다. |
| `POST /threads/posts` | 연결을 승인한 소유자가 텍스트 본문 `text`를 실제 Threads 계정에 발행합니다. |
| `DELETE /threads/connection` | 워크스페이스 소유자가 메타몬에 저장된 연결 정보와 토큰을 삭제합니다. |

유효한 토큰은 만료가 가까워지면 조회나 게시 요청 시 갱신합니다. 권한이 만료되거나 취소되면 Threads에서 다시 승인해야 합니다. 권한 철회와 데이터 삭제 콜백은 Threads 앱 시크릿으로 서명을 검증한 뒤 해당 계정의 저장된 연결 정보를 삭제합니다. 게시글은 조회 시 가져오며 메타몬 DB에 복사하지 않습니다.

### 네이버 스마트스토어 판매자 계정 연결

1. [네이버 커머스API센터](https://apicenter.commerce.naver.com/)에서 판매자가 **내 스토어 애플리케이션**을 등록하고 상품, 주문, 정산 API 그룹 권한을 선택합니다. **API호출 IP**에 메타몬 백엔드의 공인 송신 IP를 등록합니다. [권한 및 호출 제한](https://apicenter.commerce.naver.com/docs/restriction) · [호출 IP 안내](https://github.com/commerce-api-naver/commerce-api/discussions/2291)
2. 운영 DB에 [스마트스토어 인증 마이그레이션](../db/migration/20261207_naver_commerce.sql)을 적용합니다.
3. 워크스페이스 소유자가 **연동 관리 → 네이버 스마트스토어 → 스마트스토어 연결**에서 스토어 표시 이름과 애플리케이션 ID·시크릿을 입력합니다. 서버 간 OAuth 2.0 Client Credentials의 `SELF` 토큰으로 상품 조회를 확인하고, 시크릿과 토큰을 암호화해 저장합니다. 연결 해제 시 저장된 인증 정보가 삭제됩니다. [네이버 인증 규격](https://apicenter.commerce.naver.com/docs/auth)

| API | 입력 및 동작 |
| --- | --- |
| `PUT /naver/connection`, `DELETE /naver/connection` | 소유자 전용. 연결 본문은 `account`(표시 이름), `client_id`, `client_secret`. |
| `GET /naver/products` | 스마트스토어 채널 상품, 판매가, 할인가와 재고. 선택 파라미터 `originNumber`로 원상품 번호를 조회합니다. |
| `GET /naver/orders` | 주문일 `date`의 상품 주문. 선택 파라미터 `status`로 주문 상태를 지정합니다. |
| `GET /naver/sales` | 정산 기준일 `from`, `to` 사이의 부가세 신고 기준 일별 매출. 전월 말일까지 조회합니다. |
| `GET /naver/settlements` | 정산 예정일 `from`, `to` 사이의 일별 정산 내역. |

워크스페이스 참여 멤버에게 조회 권한이 있습니다. 날짜는 한국 기준 `YYYY-MM-DD`이며 매출과 정산은 한 달 이내를 조회합니다. 페이징은 1부터 시작하는 `page`와 `size`(기본 25, 최대 100)를 사용하며, 다음 페이지 여부는 `body.has_next`에 있습니다. 상품·주문·매출·정산 데이터는 화면 요청 시 조회합니다. 주문자와 수취인의 이름, 배송 주소, 연락처, 정산 계좌번호는 메타몬 응답과 데이터베이스에 포함하지 않습니다.

### 실제 Meta 광고 계정 연결

1. Meta 앱에서 Marketing API와 Facebook Login을 설정합니다. Facebook Login for Business를 사용한다면 `ads_read`, `ads_management`, `pages_show_list`, `pages_read_engagement`가 포함된 **사용자 액세스 토큰** 설정의 ID를 준비합니다.
2. 앱 설정의 Valid OAuth Redirect URIs에 백엔드 `/api/oauth/facebook/callback`의 공개 주소를 정확하게 등록하고, 백엔드 `META_REDIRECT_URI`에도 같은 주소를 지정합니다. `frontend.base-url`은 사용자가 접속하는 프론트엔드 주소입니다.
3. 백엔드에 `META_APP_ID`, `META_APP_SECRET`, 선택적으로 `META_LOGIN_CONFIG_ID`를 설정하고 [Meta OAuth 마이그레이션](../db/migration/20261207_meta_ads.sql)을 적용합니다.
4. 워크스페이스 소유자가 **Meta 계정 연결**을 누르고 Meta 로그인 후 광고 계정을 선택합니다. 앱 역할 외 이용자에게 제공할 때는 Meta 앱 검토와 필요한 권한의 승인 상태를 확인합니다.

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

새 AI 광고는 한국 시간의 게시 날짜를 기준으로 `AI_YYYYMMDD_상품명`이라는 이름으로 생성합니다. 백엔드가 실행 중이면 매일 오전 1시(한국 시간)에 이 앱에서 게시했고 Meta의 현재 이름이 `AI_`로 시작하며 활성 상태인 광고의 최근 7일 성과를 조회합니다. 활성화 후 7일이 지났고, 노출 1,000회 이상, 지출 발생, 링크 클릭률 0.8% 미만이면 새 이미지를 만들어 같은 광고 세트에 제출합니다. Meta에서 새 광고의 상태가 활성으로 확인되면 이전 광고를 일시 정지합니다.

| API | 용도 |
| --- | --- |
| `GET /meta/publishing/pages` | 소유자가 광고를 게시할 수 있는 Facebook 페이지 조회 |
| `POST /meta/publishing` | `draft_id`, `daily_budget`, `page_id`로 AI 게시 요청 |
| `GET /meta/publishing` | 게시·교체 상태와 최근 성과 조회 |
| `GET /meta/marketing/ads/{adId}`, `PUT /meta/marketing/ads/{adId}` | 소유자가 연결 계정의 광고 조회 및 수정. 상태와 이름을 수정할 수 있으며 단일 이미지 링크 광고는 카피, 랜딩 페이지 및 스튜디오 소재도 교체할 수 있습니다. |

### 스튜디오 이미지 생성

[제품 이미지 마이그레이션](../db/migration/20261207_studio_product_images.sql)을 적용합니다. `POST /drafts/product-images`에서 `file` 멀티파트로 JPEG 또는 PNG 제품 이미지를 등록하고, `GET /drafts/product-images`로 워크스페이스의 사진을 조회합니다. `/drafts/preview`에 `product_image_id`를 넣으면 선택한 사진을 참조해 광고 이미지를 생성합니다. 스튜디오의 미리보기나 저장한 소재에서 **Meta 광고 만들기**를 선택하면 랜딩 페이지와 예산을 입력하여 바로 게시를 요청합니다.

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
