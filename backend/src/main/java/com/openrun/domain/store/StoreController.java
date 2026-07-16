package com.openrun.domain.store;

import com.openrun.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @PostMapping
    public ResponseEntity<ApiResponse<Long>> create(@AuthenticationPrincipal Long memberId,
                                                     @Valid @RequestBody StoreRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("매장 등록", storeService.create(memberId, req)));
    }

    @PutMapping("/{storeId}")
    public ApiResponse<Void> update(@AuthenticationPrincipal Long memberId,
                                    @PathVariable Long storeId,
                                    @Valid @RequestBody StoreRequest req) {
        storeService.update(memberId, storeId, req);
        return ApiResponse.success("매장 수정");
    }

    @DeleteMapping("/{storeId}")
    public ApiResponse<Void> delete(@AuthenticationPrincipal Long memberId, @PathVariable Long storeId) {
        storeService.softDelete(memberId, storeId);
        return ApiResponse.success("매장 삭제");
    }

    @GetMapping
    public ApiResponse<List<StoreResponse>> list() {
        return ApiResponse.success("매장 목록", storeService.list());
    }

    @GetMapping("/{storeId}")
    public ApiResponse<StoreResponse> detail(@PathVariable Long storeId) {
        return ApiResponse.success("매장 상세", storeService.detail(storeId));
    }
}
