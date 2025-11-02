package org.lim.jinsunglimfighting.feature.history.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import org.lim.jinsunglimfighting.shared.data.BaseEntity
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(
    indexes = [
        Index(name = "idx_point_history_member_id_event_type", columnList = "memberId, eventType"),
    ],
)
class PointHistory(
    @Column(nullable = false)
    val memberId: Long,

    @Column(nullable = false)
    val eventDt: LocalDateTime,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val eventType: PointHistoryEventType,

    @Column(nullable = false)
    val amount: BigDecimal,

    @Column(nullable = false)
    val relatedId: Long,

    @Column(nullable = false)
    val description: String,
) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    val id: Long = 0L
}
