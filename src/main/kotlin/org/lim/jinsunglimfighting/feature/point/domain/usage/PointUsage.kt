package org.lim.jinsunglimfighting.feature.point.domain.usage

import jakarta.persistence.Column
import jakarta.persistence.Entity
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
        Index(name = "idx_point_usage_member_id", columnList = "memberId"),
    ],
)
class PointUsage private constructor(
    @Column(nullable = false)
    val memberId: Long,

    @Column(nullable = false)
    val orderNumber: String,

    @Column(nullable = false)
    val usedAmount: BigDecimal,
) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usage_id")
    val id: Long = 0L

    @Column(nullable = false)
    val usedAt: LocalDateTime = LocalDateTime.now()

    @Column(nullable = false)
    private var _totalCancelledAmount: BigDecimal = BigDecimal.ZERO

    val totalCancelledAmount: BigDecimal
        get() = _totalCancelledAmount

    /**
     * 사용 금액을 취소합니다.
     */
    fun cancelUsage(cancelAmount: BigDecimal) {
        // 취소 금액 검증
        if (cancelAmount <= BigDecimal.ZERO) {
            throw IllegalArgumentException("취소 금액은 0원 이상이어야 합니다.")
        }

        val newTotalCancelledAmount = _totalCancelledAmount.add(cancelAmount)
        if (newTotalCancelledAmount > usedAmount) {
            throw IllegalArgumentException("누적 취소 금액이 총 사용 금액을 초과할 수 없습니다.")
        }

        _totalCancelledAmount = newTotalCancelledAmount
    }

    companion object {

        fun create(
            memberId: Long,
            orderNumber: String,
            useAmount: BigDecimal,
        ): PointUsage {
            // 금액 검증
            if (useAmount <= BigDecimal.ZERO) {
                throw IllegalArgumentException("사용 금액은 0원 이상이어야 합니다.")
            }

            return PointUsage(
                memberId = memberId,
                orderNumber = orderNumber,
                usedAmount = useAmount,
            )
        }
    }
}
