package org.lim.jinsunglimfighting.feature.point.application.service

import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.lim.jinsunglimfighting.feature.point.application.dto.PointEarnRequest
import org.lim.jinsunglimfighting.feature.point.application.dto.PointUsageRequest
import org.lim.jinsunglimfighting.feature.point.domain.balance.PointBalance
import org.lim.jinsunglimfighting.feature.point.domain.balance.PointBalanceRepository
import org.lim.jinsunglimfighting.feature.point.domain.earning.PointEarningType
import org.lim.jinsunglimfighting.feature.policy.domain.PointPolicy
import org.lim.jinsunglimfighting.feature.policy.domain.PointPolicyRepository
import org.lim.jinsunglimfighting.feature.policy.domain.PolicyKeyType
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

@SpringBootTest
class PointServiceExceptionTest {

    @Autowired
    private lateinit var pointService: PointService

    @Autowired
    private lateinit var pointPolicyRepository: PointPolicyRepository

    @Autowired
    private lateinit var pointBalanceRepository: PointBalanceRepository

    @BeforeEach
    fun setUp() {
        val policies = listOf(
            PointPolicy(
                policyKey = PolicyKeyType.MAX_EARN_PER_TRANSACTION,
                policyValue = "100000",
            ),
            PointPolicy(
                policyKey = PolicyKeyType.MAX_BALANCE_PER_MEMBER,
                policyValue = "1000000",
            ),
        )

        pointPolicyRepository.saveAll(policies)
    }

    @Test
    @DisplayName("포인트 적립 시, 1회 거래 최대 적립 금액을 초과하면 예외 발생")
    @Transactional
    fun throwEarnPoint1() {
        // given
        val memberId = 1L

        val pointEarnRequest = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ORDER,
            amount = BigDecimal("100001.00"),
        )

        // when
        val exception = shouldThrowExactly<IllegalArgumentException> {
            pointService.earnPoint(pointEarnRequest)
        }

        // then
        exception.message shouldBe "1회 최대 적립 가능 포인트를 초과했습니다."
    }

    @Test
    @DisplayName("포인트 적립 시, 회원 별 최대 잔액을 초과하면 예외 발생")
    @Transactional
    fun throwEarnPoint2() {
        // given
        val memberId = 1L

        val pointEarnRequest = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ORDER,
            amount = BigDecimal("1.00"),
        )

        // 최대 잔액을 MAX로 설정
        val pointBalance = PointBalance(
            memberId = memberId,
        ).apply { adjustBalance(BigDecimal("1000000.00")) }
        pointBalanceRepository.save(pointBalance)

        // when
        val exception = shouldThrowExactly<IllegalArgumentException> {
            pointService.earnPoint(pointEarnRequest)
        }

        // then
        exception.message shouldBe "회원별 보유 가능한 최대 포인트를 초과했습니다."
    }

    @Test
    @DisplayName("포인트 적립 시, 만료일 이 1일 미만이면 예외 발생")
    @Transactional
    fun throwEarnPoint3() {
        // given
        val memberId = 1L

        val pointEarnRequest = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ORDER,
            amount = BigDecimal("1000.00"),
            expirationDate = LocalDate.now(),
        )

        // when
        val exception = shouldThrowExactly<IllegalArgumentException> {
            pointService.earnPoint(pointEarnRequest)
        }

        // then
        exception.message shouldBe "만료일은 최소 1일 이상이어야 합니다."
    }

    @Test
    @DisplayName("포인트 적립 시, 만료일 이 5년 이상이면 예외 발생")
    @Transactional
    fun throwEarnPoint4() {
        // given
        val memberId = 1L

        val pointEarnRequest = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ORDER,
            amount = BigDecimal("1000.00"),
            expirationDate = LocalDate.now().plusYears(5L),
        )

        // when
        val exception = shouldThrowExactly<IllegalArgumentException> {
            pointService.earnPoint(pointEarnRequest)
        }

        // then
        exception.message shouldBe "만료일은 5년 미만이어야 합니다."
    }

    @Test
    @DisplayName("포인트 적립 취소 시, 이미 사용된 적이 있는 적립 건은 취소할 수 없음")
    @Transactional
    fun throwCancelEarnPoint() {
        // given
        val memberId = 1L

        val pointEarnRequest = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ORDER,
            amount = BigDecimal("1000.00"),
        )

        val earnPointId = pointService.earnPoint(pointEarnRequest)

        val pointUsageRequest = PointUsageRequest(
            memberId = memberId,
            orderNumber = "order123",
            useAmount = BigDecimal("500.00"),
        )

        pointService.usePoint(pointUsageRequest)

        // when
        val exception = shouldThrowExactly<IllegalStateException> {
            pointService.cancelEarnedPoint(earnPointId)
        }

        // then
        exception.message shouldBe "포인트 적립이 취소 불가능한 상태입니다. (현재 잔액: 500.00, 원래 금액: 1000.00)"
    }

    @Test
    @DisplayName("포인트 사용 시, 잔액 보다 큰 금액을 사용하려고 하면 예외 발생")
    @Transactional
    fun throwUsePoint1() {
        // given
        val memberId = 1L

        val pointEarnRequest = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ORDER,
            amount = BigDecimal("1000.00"),
        )

        pointService.earnPoint(pointEarnRequest)

        val pointUsageRequest = PointUsageRequest(
            memberId = memberId,
            orderNumber = "order123",
            useAmount = BigDecimal("1500.00"),
        )

        // when
        val exception = shouldThrowExactly<IllegalArgumentException> {
            pointService.usePoint(pointUsageRequest)
        }

        // then
        exception.message shouldBe "사용하려는 포인트가 현재 잔액보다 큽니다."
    }

    @Test
    @DisplayName("포인트 사용 취소 시, 사용금액보다 큰 금액을 취소하려고 하면 예외 발생")
    @Transactional
    fun throwCancelUsePoint1() {
        // given
        val memberId = 1L

        val pointEarnRequest = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ORDER,
            amount = BigDecimal("1000.00"),
        )

        pointService.earnPoint(pointEarnRequest)

        val pointUsageRequest = PointUsageRequest(
            memberId = memberId,
            orderNumber = "order123",
            useAmount = BigDecimal("500.00"),
        )

        val usePointId = pointService.usePoint(pointUsageRequest)

        // when
        val exception = shouldThrowExactly<IllegalArgumentException> {
            pointService.cancelUsedPoint(usePointId, BigDecimal("600.00"))
        }

        // then
        exception.message shouldBe "취소 요청 금액이 취소 가능한 잔액(500.00)보다 큽니다."
    }
}
