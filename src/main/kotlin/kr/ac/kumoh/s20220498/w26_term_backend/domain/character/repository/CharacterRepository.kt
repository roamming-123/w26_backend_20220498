package kr.ac.kumoh.s20220498.w26_term_backend.repository

import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.entity.DokkaebiCharacter
import java.util.*

/**
 * 캐릭터 저장소 인터페이스
 * - Service는 이 인터페이스에만 의존 (JPA 같은 구현 기술을 몰라도 됨)
 * - 구현체: JpaCharacterRepository
 * - 모든 조회/삭제는 userId 조건을 포함해 본인 데이터만 접근 가능
 */
interface CharacterRepository {
    /** 캐릭터 저장 (신규 등록 및 수정) */
    fun save(character: DokkaebiCharacter): DokkaebiCharacter

    /** 본인 캐릭터 단건 조회, 없거나 남의 캐릭터면 null */
    fun findByIdAndUserId(id: UUID, userId: UUID): DokkaebiCharacter?

    /** 본인 캐릭터 전체 조회 (최신 등록순) */
    fun findAllByUserId(userId: UUID): List<DokkaebiCharacter>

    /** 본인 캐릭터 삭제, 삭제되었으면 true / 대상이 없으면 false */
    fun deleteByIdAndUserId(id: UUID, userId: UUID): Boolean
}