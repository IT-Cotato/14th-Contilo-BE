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

## 프로필

| 프로필 | 용도 | DB 설정 |
| --- | --- | --- |
| `local` | 개인 노트북 (기본값) | docker-compose |
| `test` | 테스트 실행 | Testcontainers가 자동 주입 |
| `dev` | 개발 서버 | 환경 변수 |
| `prod` | 운영 서버 | 환경 변수 |

`dev` · `prod`는 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` 를 환경 변수로 받습니다.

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

## 개발 규칙

- 브랜치: `feat/*` → `develop` (Squash) → `main` (Merge commit)
- 스키마 변경은 반드시 `src/main/resources/db/migration` 에 Flyway 파일로 추가 (`V20261220_1430__create_member.sql`)
- JPA `ddl-auto`는 `validate` 고정. 테이블을 자동 생성하지 않습니다
- 상세 규칙: 추후 문서로 정리해 링크

## ⚠️ 저장소가 Public입니다

비밀번호 · API 키 · 토큰 · `.pem` 파일을 커밋하지 마세요.
실수로 올렸다면 커밋을 지워도 히스토리에 남으므로, **해당 키를 즉시 폐기하고 재발급**해야 합니다.