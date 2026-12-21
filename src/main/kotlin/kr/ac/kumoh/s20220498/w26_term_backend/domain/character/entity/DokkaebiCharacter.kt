    package kr.ac.kumoh.s20220498.w26_term_backend.domain.character.entity

    import jakarta.persistence.*
    import java.time.OffsetDateTime
    import java.util.*

    @Entity
    @Table(
        name = "dokkaebi_characters",
        uniqueConstraints = [UniqueConstraint(columnNames = ["user_id", "name"])]
    )
    class DokkaebiCharacter(
        @Id
        val id: UUID = UUID.randomUUID(),
        val createdAt: OffsetDateTime = OffsetDateTime.now(),
        val userId: UUID,
        var name: String,
        var faction: String? = null,
        var role: String? = null,

        @Column(columnDefinition = "TEXT")
        var description: String

    )