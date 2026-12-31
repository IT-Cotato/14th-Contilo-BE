package com.contilo.global.response;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Slice;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        boolean hasNext,
        String nextCursor,
        Long totalCount        // 전체 개수를 표시하는 화면에서만 채움. 아니면 null
) {

    // 전체 개수가 필요한 목록용. COUNT 쿼리가 함께 나감
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.hasNext(),
                nextCursorOf(page),
                page.getTotalElements()
        );
    }

    // 무한 스크롤처럼 전체 개수가 필요 없는 목록용. COUNT 쿼리를 아낌
    public static <T> PageResponse<T> of(Slice<T> slice) {
        return new PageResponse<>(
                slice.getContent(),
                slice.hasNext(),
                nextCursorOf(slice),
                null
        );
    }

    // 지금은 다음 페이지 번호를 문자열로 담음.
    // 나중에 커서 방식으로 바꿔도 프론트는 받은 값을 그대로 돌려주기만 하면 됨
    private static String nextCursorOf(Slice<?> slice) {
        return slice.hasNext() ? String.valueOf(slice.getNumber() + 1) : null;
    }
}