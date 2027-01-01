package com.contilo.infra.s3;

import com.contilo.support.FakeFileStorage;
import com.contilo.support.FakeInfraConfiguration;
import com.contilo.support.IntegrationTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@Import(FakeInfraConfiguration.class)
class FakeFileStorageTest extends IntegrationTestSupport {

    @Autowired private FileStorage fileStorage;       // 쓰는 쪽은 인터페이스만 봄
    @Autowired private FakeFileStorage fake;          // 테스트는 가짜의 상태를 직접 만짐

    @Test
    @DisplayName("FileStorage를 주입하면 가짜 구현이 들어온다")
    void injected() {
        assertThat(fileStorage).isInstanceOf(FakeFileStorage.class);
    }

    @Test
    @DisplayName("업로드 URL을 발급해도 파일이 올라오기 전에는 없는 것으로 본다")
    void notUploadedYet() {
        var upload = fileStorage.createUploadUrl("REFERENCE", "a.png", "image/png", 2048L);

        assertThat(upload.fileKey()).startsWith("reference/");
        assertThat(upload.uploadUrl()).contains(upload.fileKey());
        assertThat(fileStorage.exists(upload.fileKey())).isFalse();
    }

    @Test
    @DisplayName("파일이 올라온 뒤에는 있는 것으로 본다")
    void uploaded() {
        var upload = fileStorage.createUploadUrl("REFERENCE", "a.png", "image/png", 2048L);
        fake.markUploaded(upload.fileKey());          // 프론트가 PUT한 상황을 만듦

        assertThat(fileStorage.exists(upload.fileKey())).isTrue();
    }
}