# 콘틸로 (CONTILO) — Backend

1인 매거진 인스타그램 크리에이터를 위한 콘텐츠 관리 서비스.
레퍼런스 저장 → 캐러셀 기획(5단계) → 발행 기록까지의 흐름을 지원합니다.

## 기술 스택

| 분류 | 기술 |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.1.4 |
| Build | Gradle (Kotlin DSL) |
| Database | PostgreSQL 18 |
| Migration | Flyway |
| ORM | Spring Data JPA |
| Auth | Spring Security + JWT |
| API 문서 | springdoc-openapi (Swagger UI) |      
| Test | JUnit 5, Testcontainers |
| Format | Spotless (google-java-format AOSP) |
| Infra | Docker, AWS (EC2 · RDS · S3 · ECR) |
| CI/CD | GitHub Actions |

## 로컬 실행

### 사전 준비

- JDK 21
- Docker Desktop
- IntelliJ IDEA **2025.2 이상** (Gradle 9 지원 버전)

### 실행

```
git clone https://github.com/IT-Cotato/14th-Contilo-BE.git
cd 14th-Contilo-BE

docker compose up -d        # 로컬 DB (PostgreSQL 18)

.\gradlew.bat bootRun       # Windows
./gradlew bootRun           # macOS / Linux
```

별도 설정 없이 `local` 프로필로 뜹니다. `http://localhost:8080`

API 문서: `http://localhost:8080/swagger-ui.html`

로컬 DB: `localhost:5432` / DB `contilo` / 계정 `contilo` · `local`

### 테스트

```
.\gradlew.bat test       # Windows
./gradlew test           # macOS / Linux
```

Testcontainers가 테스트용 PostgreSQL 컨테이너를 자동으로 띄웁니다.
**Docker Desktop이 실행 중이어야 합니다.**

### 코드 포맷

커밋하기 전에 실행합니다. 포맷이 맞지 않으면 PR의 `build` 체크가 실패합니다.

```
.\gradlew.bat spotlessApply       # Windows
./gradlew spotlessApply           # macOS / Linux
```

google-java-format의 AOSP 스타일(들여쓰기 4칸)을 씁니다.
**Gradle도 JDK 21로 실행해야 합니다.** `./gradlew --version`의 `Daemon JVM`에서 확인할 수 있습니다.

Gradle JVM은 Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM 에서 바꿀 수 있습니다.

IntelliJ 내장 포맷터는 Spotless와 규칙이 달라서, 같이 쓰면 저장할 때마다 서로 다르게 고칩니다. **Spotless Gradle** 플러그인을 쓰면 IDE에서도 같은 규칙으로 포맷됩니다.

### git blame 설정

일괄 포맷 커밋이 `git blame`을 가리지 않도록 각자 한 번씩 실행합니다. 레포에 커밋되는 설정이 아니라 로컬에만 적용됩니다.

```
git config blame.ignoreRevsFile .git-blame-ignore-revs
```

## 프로필

| 프로필 | 용도 | DB 설정 |
| --- | --- | --- |
| `local` | 개인 노트북 (기본값) | docker-compose |
| `test` | 테스트 실행 | Testcontainers가 자동 주입 |
| `dev` | 개발 서버 | 환경 변수 |
| `prod` | 운영 서버 | 환경 변수 |

## 환경 변수

`dev` · `prod`에서 주입해야 하는 값입니다. 로컬은 기본값으로 동작하므로 따로 설정하지 않아도 됩니다.

| 변수 | 로컬 기본값 | 설명 |
| --- | --- | --- |
| `DB_URL` | — | JDBC 접속 주소 |
| `DB_USERNAME` | — | DB 계정 |
| `DB_PASSWORD` | — | DB 비밀번호 |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | 허용할 프론트 주소. 쉼표로 여러 개 지정 |
| `COOKIE_DOMAIN` | (비어 있음) | 리프레시 토큰 쿠키의 도메인 |
| `COOKIE_SAME_SITE` | `Lax` | 쿠키 SameSite 속성 |
| `COOKIE_SECURE` | `false` | HTTPS에서만 쿠키를 보낼지 여부 |
| `JWT_SECRET` | 로컬 전용 기본값 | HS256 서명 키. **최소 32바이트** |

### 토큰 유효 기간

`application.yaml`에 고정되어 있습니다. 환경 변수가 아니므로 변경하려면 코드 수정 후 배포해야 합니다.

```yaml
app:
  jwt:
    access-token-validity: 30m    # 액세스 토큰
    refresh-token-validity: 14d   # 리프레시 토큰
```

### 주의

- `JWT_SECRET`의 로컬 기본값은 운영에 쓰면 안 됩니다. 서버에는 반드시 별도 값을 주입하세요
- CORS는 `allowCredentials(true)`라 와일드카드(`*`)를 쓸 수 없습니다. 주소를 정확히 적어야 합니다

## 패키지 구조

```
com.contilo
├─ global     # config, response, error, entity, auth
├─ domain     # member, auth, instagram, publish, reference, trend,
│             # routine, trash, home, project, prompt, retrospect, admin
└─ infra      # s3, instagram, llm, mail
```

각 도메인 폴더 안은 `controller` · `service` · `repository` · `entity` · `dto` 로 나눕니다.
도메인 간 통신 규칙은 추후 문서로 정리해 링크를 삽입할 예정입니다.

### 외부 API 연동

S3 · 인스타그램 · LLM · 메일처럼 외부를 호출하는 코드는 `infra` 안에 **인터페이스를 두고**, 도메인은 인터페이스만 의존합니다.

테스트에서는 가짜 구현으로 갈아끼웁니다. `FakeInfraConfiguration`에 `@Bean`으로 등록하고, 통합 테스트에 `@Import(FakeInfraConfiguration.class)`를 붙이면 됩니다.

```
infra/s3/FileStorage          # 인터페이스 (운영 코드)
support/FakeFileStorage       # 가짜 구현 (테스트 전용)
support/FakeInfraConfiguration  # 가짜 구현 등록
```

인스타그램 · LLM · 메일도 같은 패턴으로 각 도메인 담당이 추가합니다.

## 개발 규칙

- 브랜치: `feat/*` → `develop` (Squash) → `main` (Merge commit)
- 스키마 변경은 반드시 `src/main/resources/db/migration` 에 Flyway 파일로 추가 (`V20261220_1430__create_member.sql`)
- JPA `ddl-auto`는 `validate` 고정. 테이블을 자동 생성하지 않습니다
- 상세 규칙: 추후 문서로 정리해 링크

## ⚠️ 저장소가 Public입니다

비밀번호 · API 키 · 토큰 · `.pem` 파일을 커밋하지 마세요.
실수로 올렸다면 커밋을 지워도 히스토리에 남으므로, **해당 키를 즉시 폐기하고 재발급**해야 합니다.
