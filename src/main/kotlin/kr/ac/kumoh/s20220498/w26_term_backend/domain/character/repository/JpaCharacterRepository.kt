package kr.ac.kumoh.s20220498.w26_term_backend.domain.character.repository

import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.entity.DokkaebiCharacter
import kr.ac.kumoh.s20220498.w26_term_backend.repository.CharacterRepository
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

/**
 * Spring Data JPA 인터페이스
 * - 구현체는 Spring이 자동 생성 (메서드 이름으로 쿼리 생성)
 * - 모든 조회/삭제에 userId 조건을 포함해 본인 데이터만 접근하도록 제한
 */
interface SpringDataCharacterRepository : JpaRepository<DokkaebiCharacter, UUID> {
    // WHERE id = ? AND user_id = ?  (결과 없으면 null)
    fun findByIdAndUserId(id: UUID, userId: UUID): DokkaebiCharacter?

    // WHERE user_id = ? ORDER BY created_at DESC  (최신 등록순)
    fun findAllByUserIdOrderByCreatedAtDesc(userId: UUID): List<DokkaebiCharacter>

    // DELETE ... WHERE id = ? AND user_id = ?  (삭제된 행 수 반환)
    fun deleteByIdAndUserId(id: UUID, userId: UUID): Long
}

/**
 * CharacterRepository 구현체
 * - Service가 JPA 기술에 직접 의존하지 않도록 중간 계층(추상화) 역할
 * - 실제 DB 작업은 SpringDataCharacterRepository에 위임
 */
@Repository
class JpaCharacterRepository(
    private val jpaRepository: SpringDataCharacterRepository
) : CharacterRepository {

    /** 캐릭터 저장 (신규 등록 및 수정 모두 사용) */
    override fun save(character: DokkaebiCharacter): DokkaebiCharacter =
        jpaRepository.save(character)

    /** 본인 캐릭터 단건 조회, 없거나 남의 캐릭터면 null */
    override fun findByIdAndUserId(id: UUID, userId: UUID): DokkaebiCharacter? =
        jpaRepository.findByIdAndUserId(id, userId)

    /** 본인 캐릭터 전체 조회 (최신순) */
    override fun findAllByUserId(userId: UUID): List<DokkaebiCharacter> =
        jpaRepository.findAllByUserIdOrderByCreatedAtDesc(userId)

    /** 본인 캐릭터 삭제, 삭제된 행이 1개 이상이면 true */
    override fun deleteByIdAndUserId(id: UUID, userId: UUID): Boolean =
        jpaRepository.deleteByIdAndUserId(id, userId) > 0
}