package kr.ac.kumoh.s20220498.w26_term_backend.repository

import kr.ac.kumoh.s20220498.w26_term_backend.domain.character.entity.DokkaebiCharacter
import java.util.*

interface CharacterRepository{
    fun save(character: DokkaebiCharacter): DokkaebiCharacter
    fun findByIdAndUserId(id: UUID, userId: UUID): DokkaebiCharacter?
    fun findAllByUserId(userId: UUID): List<DokkaebiCharacter>
    fun deleteByIdAndUserId(id: UUID, userId: UUID): Boolean
}