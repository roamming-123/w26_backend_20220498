package kr.ac.kumoh.s20220498.w26_term_backend.domain.auth.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

/**
 * 로그인 / 회원가입 요청 DTO
 * - 두 API가 같은 형식(이메일 + 비밀번호)이라 하나로 공용 사용
 * - Controller의 @Valid와 함께 동작하여 요청값 검증
 */
@Schema(description = "로그인 및 회원가입 요청")
data class AuthRequest(
    @field:Email(message = "올바른 이메일 형식이 아닙니다.")  // 이메일 형식 검증
    @field:NotBlank(message = "이메일은 필수입니다.")          // null, 빈 문자열, 공백 불가
    @field:Schema(description = "사용자 이메일", example = "gsjang@test.com")
    val email: String,

    @field:NotBlank(message = "비밀번호는 필수입니다.")
    @field:Schema(description = "비밀번호 (최소 6자 이상)", example = "pass123") // 6자 이상은 Supabase에서 검증
    val password: String
)

/**
 * 토큰 재발급 요청 DTO
 * - access token 만료 시 refresh token을 담아 전송
 */
@Schema(description = "토큰 재발급 요청")
data class RefreshTokenRequest(
    @field:NotBlank(message = "리프레시 토큰은 필수입니다.")
    @field:Schema(description = "Supabase Refresh Token")
    val refreshToken: String
)

/**
 * Supabase 토큰 응답 DTO
 * - Supabase는 snake_case로 응답하므로 @JsonProperty로 camelCase 필드에 매핑
 * - 로그인, 토큰 재발급 응답에 공통 사용
 */
@Schema(description = "Supabase 토큰 응답")
data class SupabaseTokenResponse(
    @JsonProperty("access_token")   // API 호출 시 Authorization 헤더에 담는 JWT
    val accessToken: String,

    @JsonProperty("refresh_token")  // access token 재발급용 토큰
    val refreshToken: String,

    @JsonProperty("expires_in")     // access token 유효 시간 (초)
    val expiresIn: Long,

    @JsonProperty("token_type")     // 토큰 종류 (항상 "bearer")
    val tokenType: String
)