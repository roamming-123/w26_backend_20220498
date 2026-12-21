package kr.ac.kumoh.s20220498.w26_term_backend.domain.character.entity

import jakarta.persistence.*
import java.time.OffsetDateTime
import java.util.*

/**
 * 캐릭터 엔티티
 * - dokkaebi_characters 테이블과 매핑
 * - 같은 사용자가 같은 이름의 캐릭터를 중복 등록할 수 없음 (user_id + name 유니크)
 * - id, createdAt, userId는 val(불변), 나머지는 var(수정 가능)
 */
@Entity
@Table(
    name = "dokkaebi_characters",
    uniqueConstraints = [UniqueConstraint(columnNames = ["user_id", "name"])] // 사용자별 이름 중복 방지
)
class DokkaebiCharacter(
    @Id
    val id: UUID = UUID.randomUUID(),                   // 기본키, 생성 시 UUID 자동 발급

    val createdAt: OffsetDateTime = OffsetDateTime.now(), // 등록 시각, 생성 시 자동 지정

    val userId: UUID,                                   // 작성자(Supabase 사용자 ID), 등록 후 변경 불가

    var name: String,                                   // 이름

    var faction: String? = null,                        // 소속 (선택)

    var role: String? = null,                           // 역할 (선택)

    @Column(columnDefinition = "TEXT")                  // 긴 설명을 위해 TEXT 타입 사용
    var description: String                             // 소개
)