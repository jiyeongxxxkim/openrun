package com.openrun.domain.store;

import com.openrun.domain.member.Member;
import com.openrun.domain.member.MemberRepository;
import com.openrun.global.error.ErrorCode;
import com.openrun.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public Long create(Long memberId, StoreRequest req) {
        Member partner = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        Store store = Store.builder()
                .partner(partner)
                .name(req.name())
                .description(req.description())
                .address(req.address())
                .category(req.category())
                .build();
        return storeRepository.save(store).getId();
    }

    @CacheEvict(value = "storeDetail", key = "#storeId")
    @Transactional
    public void update(Long memberId, Long storeId, StoreRequest req) {
        // save() 호출 없음 → dirty checking으로 UPDATE 발행
        getOwned(storeId, memberId).update(req.name(), req.description(), req.address(), req.category());
    }

    @CacheEvict(value = "storeDetail", key = "#storeId")
    @Transactional
    public void softDelete(Long memberId, Long storeId) {
        getOwned(storeId, memberId).softDelete();
    }

    @Transactional(readOnly = true)
    public List<StoreResponse> list() {
        return storeRepository.findByStatus(StoreStatus.APPROVED).stream()
                .map(StoreResponse::from)
                .toList();
    }

    @Cacheable(value = "storeDetail", key = "#storeId")
    @Transactional(readOnly = true)
    public StoreResponse detail(Long storeId) {
        Store s = storeRepository.findById(storeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
        return StoreResponse.from(s);
    }

    private Store getOwned(Long storeId, Long memberId) {
        Store s = storeRepository.findById(storeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
        if (!s.isOwnedBy(memberId)) {
            throw new BusinessException(ErrorCode.STORE_ACCESS_DENIED); // IDOR 방지
        }
        return s;
    }
}
