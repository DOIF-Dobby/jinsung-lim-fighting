package org.lim.jinsunglimfighting.feature.point.domain.usage

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import org.lim.jinsunglimfighting.feature.point.domain.earning.PointEarning
import org.lim.jinsunglimfighting.shared.data.BaseEntity
import java.math.BigDecimal

@Entity
@Table(
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["usage_id", "earning_id"]),
    ],
)
class PointUsageDetail(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usage_id", nullable = false)
    val pointUsage: PointUsage,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "earning_id", nullable = false)
    val pointEarning: PointEarning,

    @Column(nullable = false)
    val usedAmount: BigDecimal,
) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usage_detail_id")
    val id: Long = 0L

    companion object {

        /**
         * 포인트 사용 상세 정보를 생성합니다.
         */
        fun create(
            pointUsage: PointUsage,
            pointEarning: PointEarning,
            usedAmount: BigDecimal,
        ): PointUsageDetail {
            // [검증] 사용한 금액은 0원보다 커야 함
            if (usedAmount <= BigDecimal.ZERO) {
                throw IllegalArgumentException("사용한 금액은 0보다 커야 합니다.")
            }

            return PointUsageDetail(
                pointUsage = pointUsage,
                pointEarning = pointEarning,
                usedAmount = usedAmount,
            )
        }
    }
}
