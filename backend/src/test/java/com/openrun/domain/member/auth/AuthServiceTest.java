package com.openrun.domain.member.auth;

import com.openrun.domain.member.Member;
import com.openrun.domain.member.MemberRepository;
import com.openrun.domain.member.Role;
import com.openrun.global.auth.JwtTokenProvider;
import com.openrun.global.error.ErrorCode;
import com.openrun.global.exception.BusinessException;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** reissue() 회전 + 탈취 재사용 차단 검증. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock MemberRepository memberRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtTokenProvider tokenProvider;
    @Mock RefreshTokenStore refreshTokenStore;
    @InjectMocks AuthService authService;

    private Member member() {
        return Member.builder()
                .email("a@b.com").password("enc").nickname("n").phoneNumber("010").role(Role.USER)
                .build();
    }

    private Claims claimsWithSubject(String sub) {
        Claims c = mock(Claims.class);
        when(c.getSubject()).thenReturn(sub);
        return c;
    }

    @Test
    void reissue_rotates_whenTokenMatches() {
        Claims c = claimsWithSubject("1");
        when(tokenProvider.parse("valid")).thenReturn(c);
        when(refreshTokenStore.find(1L)).thenReturn("valid");           // 저장값 == 전달값
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member()));
        when(tokenProvider.createAccessToken(any(), eq("USER"))).thenReturn("new-access");
        when(tokenProvider.createRefreshToken(any())).thenReturn("new-refresh");

        TokenResponse res = authService.reissue("valid");

        assertEquals("new-access", res.accessToken());
        assertEquals("new-refresh", res.refreshToken());
        verify(refreshTokenStore).save(any(), eq("new-refresh"));       // 회전: 새 refresh 저장
    }

    @Test
    void reissue_rejectsAndRevokes_whenTokenMismatch() {
        Claims c = claimsWithSubject("1");
        when(tokenProvider.parse("old")).thenReturn(c);
        when(refreshTokenStore.find(1L)).thenReturn("current");         // 저장값 != 전달값 = 탈취

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.reissue("old"));

        assertEquals(ErrorCode.TOKEN_INVALID, ex.getErrorCode());
        verify(refreshTokenStore).delete(1L);                           // 멤버 전체 무효화
        verify(tokenProvider, never()).createAccessToken(any(), any()); // 새 토큰 발급 안 함
    }

    @Test
    void reissue_rejects_whenNoStoredToken() {
        Claims c = claimsWithSubject("1");
        when(tokenProvider.parse("orphan")).thenReturn(c);
        when(refreshTokenStore.find(1L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.reissue("orphan"));
        assertEquals(ErrorCode.TOKEN_INVALID, ex.getErrorCode());
        verify(refreshTokenStore).delete(1L);
    }

    @Test
    void reissue_rejects_whenTokenInvalid() {
        when(tokenProvider.parse("bad")).thenThrow(new RuntimeException("invalid"));

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.reissue("bad"));
        assertEquals(ErrorCode.TOKEN_INVALID, ex.getErrorCode());
    }
}
