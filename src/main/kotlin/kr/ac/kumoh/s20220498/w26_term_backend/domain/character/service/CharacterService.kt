package kr.ac.kumoh.s20220498.w26_term_backend.domain.service

import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto.CharacterResponse
import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto.CreateCharacterRequest
import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.dto.UpdateCharacterRequest
import kr.ac.kumoh.s20220498.w26_term_backend.repository.CharacterRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional(readOnly = true)
class CharacterService(
    private val characterRepository: CharacterRepository
) {
    @Transactional
    fun creatCharacter(userId: UUID, request: CreateCharacterRequest): CharacterResponse {
        val saved = characterRepository.save(request.toEntity(userId))
        return CharacterResponse.from(saved)
    }

    fun getCharacter(userId: UUID, id: UUID): CharacterResponse {
        val character = characterRepository.findByIdAndUserId(id, userId)
            ?: throw NoSuchElementException("해당 캐릭터를 찾을 수 없습니다: $id")
        return CharacterResponse.from(character)
    }

    fun getAllCharacters(userId: UUID): List<CharacterResponse> =
        characterRepository.findAllByUserId(userId).map(CharacterResponse::from)

        @Transactional
        fun updateCharacter(userId: UUID, id: UUID, request: UpdateCharacterRequest): CharacterResponse {
            val existing = characterRepository.findByIdAndUserId(id, userId)
                ?: throw NoSuchElementException("해당 캐릭터를 찾을 수 없습니다: $id")

            existing.name = request.name;
            existing.faction = request.faction;
            existing.role = request.role;
            existing.description = request.description

            return CharacterResponse.from(characterRepository.save(existing))
        }

        @Transactional
        fun deleteCharacter(userId: UUID, id: UUID) {
            if (!characterRepository.deleteByIdAndUserId(id, userId)) {
                throw NoSuchElementException("삭제할 캐릭터를 찾을 수 없습니다. $id")
            }
        }
    }