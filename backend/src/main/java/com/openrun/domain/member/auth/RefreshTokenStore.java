package com.openrun.domain.member.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** 회원별 유효 Refresh Token 1개를 Redis에 보관. 회전 = 새 토큰으로 덮어쓰기. */
@Component
public class RefreshTokenStore {

    private final StringRedisTemplate redis;
    private final Duration ttl;

    public RefreshTokenStore(StringRedisTemplate redis,
                             @Value("${app.jwt.refresh-exp-days}") long refreshExpDays) {
        this.redis = redis;
        this.ttl = Duration.ofDays(refreshExpDays); // 토큰 만료와 저장 TTL 일치 → 드리프트 방지
    }

    public void save(Long memberId, String token) {
        redis.opsForValue().set(key(memberId), token, ttl);
    }

    public String find(Long memberId) {
        return redis.opsForValue().get(key(memberId));
    }

    public void delete(Long memberId) {
        redis.delete(key(memberId));
    }

    private String key(Long memberId) {
        return "refresh:" + memberId;
    }
}
