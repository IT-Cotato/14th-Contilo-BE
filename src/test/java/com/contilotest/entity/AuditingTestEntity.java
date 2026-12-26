package com.contilotest.entity;

import com.contilo.global.entity.BaseTimeEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;

// com.contilo 안에 두면 모든 통합 테스트가 스캔해 ddl-auto: validate에서 실패하므로 패키지를 분리함
@Getter
@Entity
public class AuditingTestEntity extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    protected AuditingTestEntity() {
    }

    public AuditingTestEntity(String name) {
        this.name = name;
    }

    public void rename(String name) {
        this.name = name;
    }
}
