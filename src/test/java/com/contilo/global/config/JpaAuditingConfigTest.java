package com.contilo.global.config;

import com.contilo.support.IntegrationTestSupport;
import com.contilotest.entity.AuditingTestEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@TestPropertySource(properties = "spring.jpa.hibernate.ddl-auto=update")    // 테스트용 엔티티의 테이블만 추가로 생성
class JpaAuditingConfigTest extends IntegrationTestSupport {

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("엔티티를 저장하면 생성 시각과 수정 시각이 기록된다")
    void recordsCreatedAtAndUpdatedAtOnSave() {
        OffsetDateTime before = OffsetDateTime.now().minusSeconds(1);

        AuditingTestEntity saved = saveAndReload(new AuditingTestEntity("처음"));

        OffsetDateTime after = OffsetDateTime.now().plusSeconds(1);
        assertThat(saved.getCreatedAt()).isBetween(before, after);
        assertThat(saved.getUpdatedAt()).isEqualTo(saved.getCreatedAt());
    }

    @Test
    @DisplayName("엔티티를 수정하면 수정 시각만 바뀌고 생성 시각은 유지된다")
    void updatesOnlyUpdatedAtOnModify() {
        AuditingTestEntity entity = saveAndReload(new AuditingTestEntity("처음"));
        OffsetDateTime createdAt = entity.getCreatedAt();
        OffsetDateTime updatedAt = entity.getUpdatedAt();

        entity.rename("변경");
        AuditingTestEntity modified = saveAndReload(entity);

        assertThat(modified.getCreatedAt()).isEqualTo(createdAt);
        assertThat(modified.getUpdatedAt()).isAfter(updatedAt);
    }

    // 메모리에 남은 값이 아니라 DB에 저장된 값을 확인하기 위해 비우고 다시 조회
    private AuditingTestEntity saveAndReload(AuditingTestEntity entity) {
        entityManager.persist(entity);
        entityManager.flush();
        entityManager.clear();
        return entityManager.find(AuditingTestEntity.class, entity.getId());
    }

    @TestConfiguration
    @EntityScan({"com.contilo", "com.contilotest.entity"})
    static class AuditingTestEntityConfig {
    }
}
