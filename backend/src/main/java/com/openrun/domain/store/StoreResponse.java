package com.openrun.domain.store;

import java.io.Serializable;

public record StoreResponse(Long id, String name, String description, String address,
                            String category, String status, String ownerNickname) implements Serializable {

    public static StoreResponse from(Store s) {
        return new StoreResponse(
                s.getId(), s.getName(), s.getDescription(), s.getAddress(),
                s.getCategory(), s.getStatus().name(),
                s.getPartner().getNickname());
    }
}
