package kr.ac.kumoh.s20220498.w26_term_backend.domain.auth.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kr.ac.kumoh.s20220498.w26_term_backend.domain.auth.dto.AuthRequest
import kr.ac.kumoh.s20220498.w26_term_backend.domain.auth.dto.RefreshTokenRequest
import kr.ac.kumoh.s20220498.w26_term_backend.domain.auth.dto.SupabaseTokenResponse
import kr.ac.kumoh.s20220498.w26_term_backend.domain.auth.service.AuthService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * 인증 컨트롤러
 * - 회원가입, 로그인, 토큰 재발급, 로그아웃 API 제공
 * - 실제 인증 처리는 AuthService를 통해 Supabase Auth에 위임
 */
@Tag(name = "Auth", description = "Supabase 인증 API")
@RestController
@RequestMapping("/api/v1/auth") // 모든 인증 API의 공통 경로
class AuthController(
    private val authService: AuthService // 생성자 주입
) {
    /**
     * UC-1 로그인
     * - 이메일/비밀번호 검증 후 access token, refresh token 발급
     * - @Valid: AuthRequest의 이메일 형식, 필수값 검증
     */
    @Operation(summary = "로그인 (JWT 발급)")
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: AuthRequest): ResponseEntity<SupabaseTokenResponse> =
        ResponseEntity.ok(authService.login(request)) // 200 OK + 토큰 반환

    /**
     * UC-1 회원가입
     * - Supabase에 새 사용자 계정 생성
     */
    @Operation(summary = "회원가입")
    @PostMapping("/signup")
    fun signup(@Valid @RequestBody request: AuthRequest): ResponseEntity<Map<*, *>> =
        ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request)) // 201 Created

    /**
     * UC-2 토큰 재발급
     * - access token 만료 시 refresh token으로 새 토큰 발급
     * - 프론트 axios 인터셉터가 401 응답을 받으면 자동 호출
     */
    @Operation(summary = "Access Token 재발급")
    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody request: RefreshTokenRequest): ResponseEntity<SupabaseTokenResponse> =
        ResponseEntity.ok(authService.refresh(request.refreshToken))

    /**
     * UC-2 로그아웃
     * - Authorization 헤더("Bearer ...")의 토큰으로 Supabase 세션 종료
     */
    @Operation(summary = "로그아웃")
    @PostMapping("/logout")
    fun logout(@RequestHeader("Authorization") bearerToken: String): ResponseEntity<Void> {
        authService.logout(bearerToken)
        return ResponseEntity.noContent().build() // 204 No Content (본문 없음)
    }
}