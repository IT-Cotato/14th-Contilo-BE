package com.contilo.support;

import com.contilo.infra.s3.FileStorage;
import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// 실제 S3 대신 메모리에 fileKey만 담아 두는 테스트용 구현
public class FakeFileStorage implements FileStorage {

    private final Set<String> uploaded = ConcurrentHashMap.newKeySet();

    @Override
    public PresignedUpload createUploadUrl(
            String purpose, String fileName, String contentType, long size) {
        String fileKey = purpose.toLowerCase() + "/" + UUID.randomUUID() + "-" + fileName;

        // 발급만으로는 올라온 것이 아님. 실제로는 프론트가 uploadUrl에 PUT해야 함.
        // 가짜에서는 테스트가 markUploaded()로 그 시점을 만듦
        return new PresignedUpload(
                fileKey,
                "https://fake-bucket.test/" + fileKey,
                OffsetDateTime.now().plusMinutes(10));
    }

    @Override
    public boolean exists(String fileKey) {
        return uploaded.contains(fileKey);
    }

    @Override
    public String createDownloadUrl(String fileKey) {
        return "https://fake-bucket.test/" + fileKey;
    }

    // ===== 테스트가 상태를 직접 만들 때 쓰는 메서드 =====

    // 프론트가 파일을 올린 상황을 흉내 냄
    public void markUploaded(String fileKey) {
        uploaded.add(fileKey);
    }

    // 테스트끼리 상태가 섞이지 않도록 비움
    public void clear() {
        uploaded.clear();
    }
}
