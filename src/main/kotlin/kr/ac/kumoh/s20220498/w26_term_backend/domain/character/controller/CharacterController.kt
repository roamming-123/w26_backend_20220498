package kr.ac.kumoh.s20220498.w26_term_backend.domain.character.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto.CharacterResponse
import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto.CreateCharacterRequest
import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto.UpdateCharacterRequest
import kr.ac.kumoh.s20220498.w26_term_backend.domain.service.CharacterService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import java.util.*

/**
 * 캐릭터 컨트롤러
 * - 캐릭터 등록, 조회, 수정, 삭제(CRUD) API 제공
 * - 모든 API는 로그인(JWT)이 필요하며, 본인 캐릭터만 접근 가능
 * - 사용자 식별: 요청 body가 아니라 JWT의 subject(sub = Supabase 사용자 UUID)에서 추출
 */
@Tag(name = "Character", description = "캐릭터 관리 API")
@RestController
@RequestMapping("/api/v1/characters") // 공통 경로
class CharacterController(
    private val characterService: CharacterService // 생성자 주입
) {
    /**
     * UC-4 캐릭터 등록
     * - @AuthenticationPrincipal: Spring Security가 검증한 JWT를 주입
     * - 성공 시 201 Created와 생성된 캐릭터 반환
     */
    @Operation(summary = "캐릭터 등록")
    @PostMapping
    fun createCharacter(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: CreateCharacterRequest // 이름, 소개 필수 검증
    ): ResponseEntity<CharacterResponse> {
        val userId = UUID.fromString(jwt.subject) // 토큰에서 사용자 ID 추출
        return ResponseEntity.status(HttpStatus.CREATED).body(characterService.creatCharacter(userId, request))
    }

    /**
     * UC-5 캐릭터 상세 조회
     * - 경로의 id로 조회하되, 본인 캐릭터가 아니면 조회되지 않음
     */
    @Operation(summary = "캐릭터 조회")
    @GetMapping("/{id}")
    fun getCharacter(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID // URL 경로의 캐릭터 ID
    ): ResponseEntity<CharacterResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(characterService.getCharacter(userId, id))
    }

    /**
     * UC-3 캐릭터 전체 목록 조회
     * - 로그인한 사용자 본인의 캐릭터만 반환 (최신 등록순)
     */
    @Operation(summary = "캐릭터 전체 조회")
    @GetMapping
    fun getAllCharacters(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<List<CharacterResponse>> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(characterService.getAllCharacters(userId))
    }

    /**
     * UC-5 캐릭터 수정
     * - 본인 캐릭터의 이름, 소속, 역할, 설명 수정
     */
    @Operation(summary = "캐릭터 수정")
    @PutMapping("/{id}")
    fun updateCharacter(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateCharacterRequest
    ): ResponseEntity<CharacterResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(characterService.updateCharacter(userId, id, request))
    }

    /**
     * UC-5 캐릭터 삭제
     * - 성공 시 204 No Content (본문 없음)
     * - @ResponseStatus로 상태 코드를 지정하므로 반환 타입이 없음
     */
    @Operation(summary = "캐릭터 삭제")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteCharacter(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ) {
        val userId = UUID.fromString(jwt.subject)
        characterService.deleteCharacter(userId, id)
    }
}