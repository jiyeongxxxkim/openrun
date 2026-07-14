package com.openrun.domain.member.auth;

import com.openrun.domain.member.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** role 미지정 시 USER, PARTNER 선택 가능, ADMIN은 서비스에서 무시. */
public record SignupRequest(
        @Email @NotBlank String email,
        @NotBlank String password,
        @NotBlank String nickname,
        @NotBlank String phoneNumber,
        Role role) {
}
