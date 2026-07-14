package com.openrun.domain.member.auth;

public record TokenResponse(String accessToken, String refreshToken, String role) {
}
