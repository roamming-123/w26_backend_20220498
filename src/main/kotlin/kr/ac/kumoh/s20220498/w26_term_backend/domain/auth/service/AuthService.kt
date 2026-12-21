package kr.ac.kumoh.s20220498.w26_term_backend.domain.auth.service

import kr.ac.kumoh.s20220498.w26_term_backend.domain.auth.dto.AuthRequest
import kr.ac.kumoh.s20220498.w26_term_backend.domain.auth.dto.SupabaseTokenResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

/**
 * 인증 서비스
 * - 자체 인증 로직 없이 Supabase Auth REST API를 호출해 인증 처리
 * - 회원가입, 로그인, 토큰 재발급, 로그아웃 담당
 */
@Service
class AuthService(
    @Value($$"${supabase.url}") supabaseUrl: String,                  // application.yml의 Supabase 프로젝트 URL
    @Value($$"${supabase.publishable-key}") publishableKey: String    // Supabase 공개용 API 키
) {
    // Supabase 호출용 HTTP 클라이언트 (공통 설정을 한 번만 지정)
    private val restClient = RestClient.builder()
        .baseUrl(supabaseUrl)                                          // 모든 요청의 기본 URL
        .defaultHeader("apikey", publishableKey)                       // Supabase 요청에 필수인 API 키 헤더
        .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE) // JSON 요청
        .build()

    /**
     * 로그인
     * - 이메일/비밀번호로 Supabase에 인증 요청
     * - 성공 시 access token, refresh token 반환
     */
    fun login(request: AuthRequest): SupabaseTokenResponse =
        restClient.post()
            .uri("/auth/v1/token?grant_type=password")      // 비밀번호 방식 로그인
            .body(
                mapOf(
                    "email" to request.email,
                    "password" to request.password
                )
            )
            .retrieve()                                      // 요청 전송 (4xx, 5xx는 예외 발생)
            .body(SupabaseTokenResponse::class.java)         // 응답 JSON을 DTO로 변환
            ?: throw IllegalStateException("Supabase 로그인 응답이 비어 있습니다.") // 응답 본문이 null일 때

    /**
     * 회원가입
     * - Supabase에 새 사용자 생성
     * - 응답 구조가 다양해 Map으로 받음
     */
    fun signup(request: AuthRequest): Map<*, *> =
        restClient.post()
            .uri("/auth/v1/signup")
            .body(
                mapOf(
                    "email" to request.email,
                    "password" to request.password
                )
            )
            .retrieve()
            .body(Map::class.java)
            ?: throw IllegalStateException("Supabase 회원가입 응답이 비어 있습니다.")

    /**
     * 토큰 재발급
     * - refresh token으로 새 access token(및 refresh token) 발급
     */
    fun refresh(refreshToken: String): SupabaseTokenResponse =
        restClient.post()
            .uri("/auth/v1/token?grant_type=refresh_token")  // refresh token 방식
            .body(mapOf("refresh_token" to refreshToken))
            .retrieve()
            .body(SupabaseTokenResponse::class.java)
            ?: throw IllegalStateException("Supabase 토큰 갱신 응답이 비어 있습니다.")

    /**
     * 로그아웃
     * - 사용자의 access token을 Authorization 헤더로 전달해 Supabase 세션 종료
     * - 응답 본문이 없으므로 toBodilessEntity() 사용
     */
    fun logout(bearerToken: String) {
        restClient.post()
            .uri("/auth/v1/logout")
            .header("Authorization", bearerToken)            // "Bearer {access_token}"
            .retrieve()
            .toBodilessEntity()
    }
}