package com.openrun.domain.member.auth;

import com.openrun.domain.member.Member;
import com.openrun.domain.member.MemberRepository;
import com.openrun.domain.member.Role;
import com.openrun.global.auth.JwtTokenProvider;
import com.openrun.global.error.ErrorCode;
import com.openrun.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenStore refreshTokenStore;

    @Transactional
    public Long signup(SignupRequest req) {
        if (memberRepository.existsByEmail(req.email())) throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        if (memberRepository.existsByNickname(req.nickname())) throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);

        Role role = (req.role() == Role.PARTNER) ? Role.PARTNER : Role.USER; // ADMIN 가입 불가 → 강제 USER
        Member m = Member.builder()
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .nickname(req.nickname())
                .phoneNumber(req.phoneNumber())
                .role(role)
                .build();
        return memberRepository.save(m).getId();
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        Member m = memberRepository.findByEmail(req.email())
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        if (!passwordEncoder.matches(req.password(), m.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD);
        }
        return issue(m);
    }

    /**
     * TODO(직접 구현): Refresh 회전 + 탈취 재사용 차단  🔨🔁
     *
     * 알고리즘:
     *  1. tokenProvider.parse(refreshToken) → 만료·위변조면 JwtException (여기선 COM005/006으로 매핑되게 예외)
     *  2. Long memberId = Long.valueOf(claims.getSubject())
     *  3. String stored = refreshTokenStore.find(memberId)
     *  4. 탈취 판정: stored == null || !stored.equals(refreshToken)
     *       → refreshTokenStore.delete(memberId)  // 해당 멤버 전체 무효화(재사용 공격 차단)
     *       → throw new BusinessException(ErrorCode.TOKEN_INVALID)
     *  5. 정상: Member m = memberRepository.findById(memberId).orElseThrow(... MEMBER_NOT_FOUND)
     *       → return issue(m)   // 새 access+refresh 발급 + 저장(=회전, 옛 refresh 폐기됨)
     *
     * 검증(직접): 로그인 → 옛 refresh 보관 → reissue 1회 → 옛 refresh로 다시 reissue → 거부(+무효화) 되는지.
     */
    public TokenResponse reissue(String refreshToken) {

        Long memberId;
        try{
            memberId = Long.valueOf(tokenProvider.parse(refreshToken).getSubject());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        var stored = refreshTokenStore.find(memberId);
        if(stored==null||!stored.equals(refreshToken)){
            refreshTokenStore.delete(memberId);
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
        var member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        return issue(member);

    }


    public void logout(Long memberId) {
        refreshTokenStore.delete(memberId);
    }

    /** access+refresh 발급 후 refresh 저장(회전 시에도 재사용). */
    private TokenResponse issue(Member m) {
        String access = tokenProvider.createAccessToken(m.getId(), m.getRole().name());
        String refresh = tokenProvider.createRefreshToken(m.getId());
        refreshTokenStore.save(m.getId(), refresh);
        return new TokenResponse(access, refresh, m.getRole().name());
    }
}
