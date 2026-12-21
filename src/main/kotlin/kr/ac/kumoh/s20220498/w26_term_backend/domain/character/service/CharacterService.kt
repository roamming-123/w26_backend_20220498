package kr.ac.kumoh.s20220498.w26_term_backend.domain.service

import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto.CharacterResponse
import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto.CreateCharacterRequest
import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto.UpdateCharacterRequest
import kr.ac.kumoh.s20220498.w26_term_backend.repository.CharacterRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

/**
 * 캐릭터 서비스
 * - 캐릭터 CRUD 비즈니스 로직 담당
 * - 클래스 전체는 읽기 전용 트랜잭션(readOnly = true), 데이터를 변경하는 메서드만 @Transactional로 덮어씀
 * - 모든 작업에 userId를 함께 사용해 본인 캐릭터만 처리
 */
@Service
@Transactional(readOnly = true)
class CharacterService(
    private val characterRepository: CharacterRepository // 인터페이스에 의존
) {
    /**
     * UC-4 캐릭터 등록
     * - 요청 DTO를 Entity로 변환(토큰의 userId 지정) 후 저장
     */
    @Transactional
    fun creatCharacter(userId: UUID, request: CreateCharacterRequest): CharacterResponse {
        val saved = characterRepository.save(request.toEntity(userId))
        return CharacterResponse.from(saved) // Entity -> 응답 DTO
    }

    /**
     * UC-5 캐릭터 상세 조회
     * - 본인 캐릭터가 없으면 NoSuchElementException (예외 핸들러에서 404 처리)
     */
    fun getCharacter(userId: UUID, id: UUID): CharacterResponse {
        val character = characterRepository.findByIdAndUserId(id, userId)
            ?: throw NoSuchElementException("해당 캐릭터를 찾을 수 없습니다: $id")
        return CharacterResponse.from(character)
    }

    /**
     * UC-3 캐릭터 전체 목록 조회
     * - 본인 캐릭터를 최신순으로 조회 후 응답 DTO 리스트로 변환
     */
    fun getAllCharacters(userId: UUID): List<CharacterResponse> =
        characterRepository.findAllByUserId(userId).map(CharacterResponse::from)

    /**
     * UC-5 캐릭터 수정
     * - 본인 캐릭터를 조회한 뒤 필드 값을 변경
     * - 트랜잭션 안에서 변경 감지(dirty checking)로 UPDATE 실행
     */
    @Transactional
    fun updateCharacter(userId: UUID, id: UUID, request: UpdateCharacterRequest): CharacterResponse {
        val existing = characterRepository.findByIdAndUserId(id, userId)
            ?: throw NoSuchElementException("해당 캐릭터를 찾을 수 없습니다: $id")

        existing.name = request.name
        existing.faction = request.faction
        existing.role = request.role
        existing.description = request.description

        return CharacterResponse.from(characterRepository.save(existing))
    }

    /**
     * UC-5 캐릭터 삭제
     * - 삭제된 행이 없으면(없거나 남의 캐릭터) NoSuchElementException
     */
    @Transactional
    fun deleteCharacter(userId: UUID, id: UUID) {
        if (!characterRepository.deleteByIdAndUserId(id, userId)) {
            throw NoSuchElementException("삭제할 캐릭터를 찾을 수 없습니다. $id")
        }
    }
}