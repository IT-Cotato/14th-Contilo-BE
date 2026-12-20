package com.contilo.global.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.OffsetDateTime;

@Getter
@MappedSuperclass                                   // 테이블 없이 필드만 자식에게 물려줌
@EntityListeners(AuditingEntityListener.class)      // 저장·수정 시각 자동 기록
public abstract class BaseTimeEntity {

    @CreatedDate
    @Column(nullable = false, updatable = false)    // 생성 후 변경 불가
    private OffsetDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
}