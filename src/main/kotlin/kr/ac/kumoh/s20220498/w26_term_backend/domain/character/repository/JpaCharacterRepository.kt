package kr.ac.kumoh.s20220498.w26_term_backend.domain.character.repository
import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.entity.DokkaebiCharacter
import kr.ac.kumoh.s20220498.w26_term_backend.repository.CharacterRepository
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

interface SpringDataCharacterRepository : JpaRepository<DokkaebiCharacter, UUID> {
    fun findByIdAndUserId(id : UUID, userId: UUID): DokkaebiCharacter
    fun findAllByUserIdOrderByCreatedAtDesc(userId: UUID): List<DokkaebiCharacter>
    fun deleteByIdAndUserId(id: UUID, userId: UUID): Long
}

@Repository
class JpaCharacterRepository(
    private val jpaRepository: SpringDataCharacterRepository
) : CharacterRepository {

    override fun save(character: DokkaebiCharacter): DokkaebiCharacter =
        jpaRepository.save(character)

    override fun findByIdAndUserId(id: UUID, userId: UUID): DokkaebiCharacter? =
        jpaRepository.findByIdAndUserId(id, userId)

    override fun findAllByUserId(userId: UUID): List<DokkaebiCharacter> =
        jpaRepository.findAllByUserIdOrderByCreatedAtDesc(userId)

    override fun  deleteByIdAndUserId(id: UUID, userId: UUID): Boolean =
        jpaRepository.deleteByIdAndUserId(id, userId) > 0
    }

