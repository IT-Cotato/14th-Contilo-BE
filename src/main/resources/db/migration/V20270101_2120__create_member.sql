-- members 테이블 생성
-- 14개 테이블이 FK로 참조하는 기준 테이블임

CREATE TABLE members (
    id                bigint       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email             varchar(254) UNIQUE,                 -- 카카오는 이메일이 없을 수 있어 비울 수 있음. 소문자로 저장함
    password_hash     varchar(100),                        -- 소셜 가입이면 비어 있음
    nickname          varchar(20),                         -- 온보딩 1/3에서 입력함
    profile_image_key varchar(300),                        -- S3 파일 위치
    onboarding_step   varchar(20)  NOT NULL,               -- PROFILE / MAGAZINE / INSTAGRAM / DONE
    login_fail_count  int          NOT NULL DEFAULT 0,     -- 5번 연속 틀리면 5분 잠금 (O01-A)
    locked_until      timestamptz,                         -- 잠금이 풀리는 시각
    tokens_valid_from timestamptz,                         -- 이 시각 이전에 발급된 토큰을 막을 때 쓸 자리. 기획 확정 전이라 아직 사용하지 않음 (O01-F)
    created_at        timestamptz  NOT NULL DEFAULT now(),
    updated_at        timestamptz  NOT NULL DEFAULT now()
);