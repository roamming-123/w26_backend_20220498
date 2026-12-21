package kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.entity.DokkaebiCharacter
import java.time.OffsetDateTime
import java.util.*

/**
 * 캐릭터 생성 요청 DTO (UC-4)
 * - 이름, 소개는 필수 / 소속, 역할은 선택(null 허용)
 * - userId 필드가 있지만 실제로는 사용하지 않음
 *   (서버가 JWT의 subject에서 추출한 userId를 toEntity()로 전달)
 */
@Schema(description = "캐릭터 생성 요청")
data class CreateCharacterRequest(
    @field:Schema(description = "작성자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val userId: UUID,

    @field:NotBlank(message = "이름은 필수입니다.")   // null, 빈 문자열, 공백 불가
    @field:Schema(description = "이름", example = "해월")
    val name: String,

    // 소속 (선택)
    @field:Schema(description = "소속", example = "낭월문")
    val faction: String? = null,

    // 역할 (선택)
    @field:Schema(description = "역할", example = "수습 도사")
    val role: String? = null,

    // 설명 (필수)
    @field:NotBlank(message = "소개는 필수입니다.")
    @field:Schema(description = "소개", example = "해씨 집안의 둘째 딸.")
    val description: String
) {
    /**
     * DTO -> Entity 변환
     * - 토큰에서 추출한 userId를 받아 작성자로 지정
     * - id, createdAt은 Entity의 기본값으로 자동 생성
     */
    fun toEntity(userid: UUID) = DokkaebiCharacter(
        userId = userid,
        name = name,
        faction = faction,
        role = role,
        description = description
    )
}

/**
 * 캐릭터 수정 요청 DTO (UC-5)
 * - 수정 가능한 필드만 포함 (id, userId, createdAt은 변경 불가)
 */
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

/**
 * 캐릭터 응답 DTO
 * - Entity를 그대로 노출하지 않고 필요한 필드만 클라이언트에 반환
 * - 등록, 조회, 수정 API 응답에 공통 사용
 */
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
        /** Entity -> 응답 DTO 변환 */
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