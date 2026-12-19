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

@Tag(name = "Character", description = "캐릭터 관리 API")
@RestController
@RequestMapping("/api/v1/characters")
class CharacterController(
    private val characterService: CharacterService
) {
    @Operation(summary = "캐릭터 등록")
    @PostMapping
    fun createCharacter(
        @AuthenticationPrincipal jwt : Jwt,
        @Valid @RequestBody request: CreateCharacterRequest
    ): ResponseEntity<CharacterResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.status(HttpStatus.CREATED).body(characterService.creatCharacter(userId, request))
    }

    @Operation(summary = "캐릭터 조회")
    @GetMapping("/{id}")
    fun getCharacter(@AuthenticationPrincipal jwt : Jwt,
            @PathVariable id : UUID):
            ResponseEntity<CharacterResponse> {
        val userId = UUID.fromString(jwt.subject)
        return  ResponseEntity.ok(characterService.getCharacter(userId, id))
    }

    @Operation(summary = "캐릭터 전체 조회")
    @GetMapping
    fun getAllCharacters(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<List<CharacterResponse>> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(characterService.getAllCharacters(userId))
    }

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

    @Operation(summary = "캐릭터 삭제")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteCharacter(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID) {
        val userId = UUID.fromString(jwt.subject)
        characterService.deleteCharacter(userId, id)
    }
}