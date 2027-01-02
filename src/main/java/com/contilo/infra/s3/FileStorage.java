package com.contilo.infra.s3;

import java.time.OffsetDateTime;

// S3 접근을 감싸는 창구. 테스트에서는 가짜 구현으로 갈아끼움
public interface FileStorage {

    // 프론트가 파일을 직접 올릴 presigned URL을 발급함 (API 18)
    PresignedUpload createUploadUrl(String purpose, String fileName, String contentType, long size);

    // 저장 API에서 파일이 실제로 올라왔는지 확인함 (API 18)
    boolean exists(String fileKey);

    // 조회용 URL. 시간이 지나면 만료되므로 매번 새로 발급함 (API 45)
    String createDownloadUrl(String fileKey);

    // 발급 결과 묶음. fileKey는 저장 API에 넘기고, uploadUrl에는 프론트가 PUT함
    record PresignedUpload(String fileKey, String uploadUrl, OffsetDateTime expiresAt) {}
}
