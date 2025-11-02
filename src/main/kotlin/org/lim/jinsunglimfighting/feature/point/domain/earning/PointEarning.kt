package org.lim.jinsunglimfighting.feature.point.domain.earning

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
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(
    indexes = [
        Index(name = "idx_point_earning_member_id", columnList = "memberId"),
    ],
)
class PointEarning internal constructor(
    @Column(nullable = false)
    val memberId: Long,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val earningType: PointEarningType,

    @Column(nullable = false)
    val originalAmount: BigDecimal,

    @Column(nullable = false)
    val expirationDate: LocalDate,

    availableAmount: BigDecimal? = null,
) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "earning_id")
    val id: Long = 0L

    @Column(nullable = false, updatable = false)
    val earnedAt: LocalDateTime = LocalDateTime.now()

    @Column(nullable = false)
    private var _availableAmount: BigDecimal = availableAmount ?: originalAmount

    val availableAmount: BigDecimal
        get() = _availableAmount

    /**
     * 사용 가능한 잔액에서 포인트를 차감합니다.
     */
    fun deduct(amountToDeduct: BigDecimal) {
        // 차감할 금액이 0원 이하인지 확인
        if (amountToDeduct <= BigDecimal.ZERO) {
            throw IllegalArgumentException("차감할 금액은 0보다 커야 합니다.")
        }

        // 현재 잔액이 차감할 금액보다 적은지 확인
        if (_availableAmount < amountToDeduct) {
            throw IllegalArgumentException("차감할 금액이 현재 잔액보다 많습니다. (잔액: $_availableAmount, 요청: $amountToDeduct)")
        }

        // 잔액을 차감
        this._availableAmount -= amountToDeduct
    }

    /**
     * 잔액을 복원합니다.
     */
    fun restore(amountToRestore: BigDecimal) {
        // 복원할 금액이 0원 이하인지 확인
        if (amountToRestore <= BigDecimal.ZERO) {
            throw IllegalArgumentException("복원할 금액은 0보다 커야 합니다.")
        }

        // 복원 후 잔액이 원래 금액을 초과하지 않도록 확인
        if (_availableAmount + amountToRestore > originalAmount) {
            throw IllegalArgumentException("복원할 금액이 원래 금액을 초과합니다. (현재 잔액: $_availableAmount, 요청: $amountToRestore, 원래 금액: $originalAmount)")
        }

        // 잔액을 복원
        this._availableAmount += amountToRestore
    }

    /**
     * 포인트 적립이 취소 가능한지 여부를 반환합니다.
     * - 적립된 포인트가 원래 금액과 동일하면 취소 가능
     */
    fun isCancelable(): Boolean {
        return availableAmount == originalAmount
    }

    /**
     * 포인트 적립을 취소합니다.
     * - 취소 시 잔액을 0으로 설정
     * - 취소 불가능한 상태에서 호출 시 예외 발생
     */
    fun cancel() {
        if (!isCancelable()) {
            throw IllegalStateException("포인트 적립이 취소 불가능한 상태입니다. (현재 잔액: $availableAmount, 원래 금액: $originalAmount)")
        }

        // 취소 시 잔액을 0으로 설정
        this._availableAmount = BigDecimal.ZERO
    }

    companion object {

        /**
         * 포인트 적립을 생성하는 팩토리 메서드입니다.
         * - 모든 포인트는 만료일이 존재하며, 최소 1일이상 최대 5년 미만의 만료일을 부여할 수 있다. (기본 365일)
         */
        fun create(
            memberId: Long,
            earningType: PointEarningType,
            amount: BigDecimal,
            expirationDateInput: LocalDate?,
        ): PointEarning {
            // 금액 검증
            if (amount < BigDecimal.ONE) {
                throw IllegalArgumentException("적립 금액은 1원 이상이어야 합니다.")
            }

            val today = LocalDate.now()

            // 만료일이 주어지지 않은 경우 기본값으로 1년 후를 사용
            val expirationDate = expirationDateInput ?: today.plusDays(365L)

            // 만료일이 1일 이상인지 확인
            if (expirationDate < today.plusDays(1L)) {
                throw IllegalArgumentException("만료일은 최소 1일 이상이어야 합니다.")
            }

            // 만료일이 5년 이내인지 확인
            if (expirationDate >= today.plusYears(5L)) {
                throw IllegalArgumentException("만료일은 5년 미만이어야 합니다.")
            }

            return PointEarning(
                memberId = memberId,
                originalAmount = amount,
                earningType = earningType,
                expirationDate = expirationDate,
            )
        }
    }
}
