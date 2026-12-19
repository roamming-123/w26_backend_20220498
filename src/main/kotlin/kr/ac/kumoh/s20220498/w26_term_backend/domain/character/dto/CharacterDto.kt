package kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.entity.DokkaebiCharacter
import java.time.OffsetDateTime
import java.util.*


@Schema(description = "캐릭터 생성 요청")
data class CreateCharacterRequest(
    @field:Schema(description = "작성자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val userId: UUID,

    @field:NotBlank(message = "이름은 필수입니다.")
    @field:Schema(description = "이름", example = "해월")
    val name: String,

    // 소속
    @field:Schema(description = "소속", example = "낭월문")
    val faction: String? = null,

    // 역할
    @field:Schema(description = "역할", example = "수습 도사")
    val role: String? = null,

    // 설명
    @field:NotBlank(message = "소개는 필수입니다.")
    @field:Schema(description = "소개", example = "해씨 집안의 둘째 딸.")
    val description: String
) {
    fun toEntity(userid: UUID) = DokkaebiCharacter(
        userId = userid,
        name = name,
        faction = faction,
        role = role,
        description = description
    )
}

@Schema(description = "캐릭터 수정 요청")
data class UpdateCharacterRequest(
    @field:NotBlank
    @field:Schema(example = "해월")
    val name: String,

    @field:Schema(example = "낭월문")
    val faction: String? = null,

    @field:Schema(example = "수습 도사")
    val role: String? = null,

    @field:NotBlank
    @field:Schema(example = "해씨 집안의 둘째 딸.")
    val description: String
)

@Schema(description = "캐릭터 응답")
data class CharacterResponse(
    val id: UUID,
    val createdAt: OffsetDateTime,
    val userId: UUID,
    val name: String,
    val faction: String?,
    val role: String?,
    val description: String
) {
    companion object {
        fun from(character: DokkaebiCharacter) = CharacterResponse(
            id = character.id,
            createdAt = character.createdAt,
            userId = character.userId,
            name = character.name,
            faction = character.faction,
            role = character.role,
            description = character.description
        )
    }
}