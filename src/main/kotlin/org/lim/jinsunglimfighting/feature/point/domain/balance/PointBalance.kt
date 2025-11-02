package org.lim.jinsunglimfighting.feature.point.domain.balance

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import org.lim.jinsunglimfighting.shared.data.BaseEntity
import java.math.BigDecimal

@Entity
@Table(
    indexes = [
        Index(name = "idx_point_balance_member_id", columnList = "memberId"),
    ],
)
class PointBalance(
    @Column(nullable = false, unique = true)
    val memberId: Long,

) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "balance_id")
    val id: Long = 0L

    @Column(nullable = false)
    private var _balance: BigDecimal = BigDecimal.ZERO

    val balance: BigDecimal
        get() = _balance

    /**
     * 포인트 잔액에 지정된 금액을 추가합니다.
     */
    fun adjustBalance(amount: BigDecimal) {
        _balance += amount

        if (_balance < BigDecimal.ZERO) {
            throw IllegalArgumentException("포인트 잔액은 0원 이상이어야 합니다.")
        }
    }
}
