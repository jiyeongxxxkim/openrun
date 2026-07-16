package com.openrun.domain.store;

import jakarta.validation.constraints.NotBlank;

/** 생성·수정 공용. */
public record StoreRequest(
        @NotBlank String name,
        String description,
        @NotBlank String address,
        String category) {
}
