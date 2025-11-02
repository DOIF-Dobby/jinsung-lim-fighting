package org.lim.jinsunglimfighting.feature.point.domain.usage

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import org.lim.jinsunglimfighting.shared.data.BaseEntity
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
class PointUsageCancelled(
    val memberId: Long,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "originalusage_id", nullable = false)
    val originalPointUsage: PointUsage,

    @Column(nullable = false)
    val cancelAmount: BigDecimal,

) : BaseEntity() {

    @Column(nullable = false)
    val cancelledAt: LocalDateTime = LocalDateTime.now()

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cancel_id")
    val id: Long = 0L

    companion object {

        fun create(
            memberId: Long,
            originalPointUsage: PointUsage,
            cancelAmount: BigDecimal,
        ): PointUsageCancelled {
            if (cancelAmount <= BigDecimal.ZERO) {
                throw IllegalArgumentException("취소 금액은 0보다 커야 합니다.")
            }

            return PointUsageCancelled(
                memberId = memberId,
                originalPointUsage = originalPointUsage,
                cancelAmount = cancelAmount,
            )
        }
    }
}
