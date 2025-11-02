package org.lim.jinsunglimfighting.feature.point.application.service

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.lim.jinsunglimfighting.feature.point.application.dto.PointEarnRequest
import org.lim.jinsunglimfighting.feature.point.application.dto.PointUsageRequest
import org.lim.jinsunglimfighting.feature.point.domain.balance.PointBalance
import org.lim.jinsunglimfighting.feature.point.domain.balance.PointBalanceRepository
import org.lim.jinsunglimfighting.feature.point.domain.earning.PointEarning
import org.lim.jinsunglimfighting.feature.point.domain.earning.PointEarningRepository
import org.lim.jinsunglimfighting.feature.point.domain.earning.PointEarningType
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsage
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsageCancelledRepository
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsageDetail
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsageDetailRepository
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsageRepository
import org.lim.jinsunglimfighting.feature.policy.domain.PointPolicy
import org.lim.jinsunglimfighting.feature.policy.domain.PointPolicyRepository
import org.lim.jinsunglimfighting.feature.policy.domain.PolicyKeyType
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

@SpringBootTest
class PointServiceTest {

    @Autowired
    private lateinit var pointService: PointService

    @Autowired
    private lateinit var pointEarningRepository: PointEarningRepository

    @Autowired
    private lateinit var pointUsageRepository: PointUsageRepository

    @Autowired
    private lateinit var pointPolicyRepository: PointPolicyRepository

    @Autowired
    private lateinit var pointBalanceRepository: PointBalanceRepository

    @Autowired
    private lateinit var pointUsageDetailRepository: PointUsageDetailRepository

    @Autowired
    private lateinit var pointUsageCancelledRepository: PointUsageCancelledRepository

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
    @DisplayName("포인트 적립 테스트")
    @Transactional
    fun testEarnPoint() {
        // given
        val memberId = 1L
        val today = LocalDate.now()

        val pointEarnRequest = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ORDER,
            amount = BigDecimal("1000.00"),
        )

        // when
        pointService.earnPoint(pointEarnRequest)

        // then
        // 포인트 적립이 쌓여야 함
        val earning = pointEarningRepository.findAll()[0]

        earning.memberId shouldBe memberId
        earning.earningType shouldBe PointEarningType.ORDER
        earning.originalAmount shouldBe BigDecimal("1000.00")
        earning.availableAmount shouldBe BigDecimal("1000.00")
        earning.expirationDate shouldBe today.plusDays(365L) // 기본 만료일 365일

        // 포인트 잔액이 업데이트 되어야 함
        val balance = pointBalanceRepository.findByMemberId(memberId)!!
        balance shouldNotBe null
        balance.memberId shouldBe memberId
        balance.balance shouldBe BigDecimal("1000.00")
    }

    @Test
    @DisplayName("적립 취소 테스트")
    @Transactional
    fun testCancelEarnedPoint() {
        // given
        val memberId = 1L

        val pointEarnRequest = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ADMIN_MANUAL,
            amount = BigDecimal("1000.00"),
        )

        // 포인트 적립 1000원
        val savedEarningPointId = pointService.earnPoint(pointEarnRequest)

        // when
        pointService.cancelEarnedPoint(
            earningId = savedEarningPointId,
        )

        // then
        // 포인트 적립 건이 취소되어야 함
        val earnings = pointEarningRepository.findAll()
        earnings.size shouldBe 1

        val earning = earnings[0]
        earning.id shouldBe savedEarningPointId
        earning.memberId shouldBe memberId
        earning.earningType shouldBe PointEarningType.ADMIN_MANUAL
        earning.originalAmount shouldBe BigDecimal("1000.00")
        earning.availableAmount shouldBe BigDecimal("0") // 취소되어 0원

        // 포인트 잔액이 업데이트 되어야 함
        val balance = pointBalanceRepository.findByMemberId(memberId)!!
        balance shouldNotBe null
        balance.memberId shouldBe memberId
        balance.balance shouldBe BigDecimal("0.00") // 취소되어 잔액 0원
    }

    @Test
    @DisplayName("포인트 사용 테스트")
    @Transactional
    fun testUsePoint() {
        // given
        val memberId = 1L

        val pointEarnRequest1 = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ADMIN_MANUAL,
            amount = BigDecimal("1000.00"),
        )

        val pointEarnRequest2 = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ORDER,
            amount = BigDecimal("500.00"),
        )

        // 포인트 적립 1000원
        pointService.earnPoint(pointEarnRequest1)
        // 포인트 적립 500원
        pointService.earnPoint(pointEarnRequest2)

        val pointUsageRequest = PointUsageRequest(
            memberId = memberId,
            orderNumber = "ORDER_1234",
            useAmount = BigDecimal("1200.00"),
        )

        // when
        pointService.usePoint(pointUsageRequest)

        // then
        // 포인트 사용 후 적립 건 조회
        val earnings = pointEarningRepository.findAll()

        // 관리자 수기 적립 건이 가장 먼저 사용되어야 함
        val adminManualEarning = earnings.find { it.earningType == PointEarningType.ADMIN_MANUAL }!!
        adminManualEarning.memberId shouldBe memberId
        adminManualEarning.originalAmount shouldBe BigDecimal("1000.00")
        adminManualEarning.availableAmount shouldBe BigDecimal("0.00")

        // 주문 적립 건이 사용되었지만 남아 있어야 함
        val orderEarning = earnings.find { it.earningType == PointEarningType.ORDER }!!
        orderEarning.memberId shouldBe memberId
        orderEarning.originalAmount shouldBe BigDecimal("500.00")
        orderEarning.availableAmount shouldBe BigDecimal("300.00")

        // 포인트 잔액이 업데이트 되어야 함
        val balance = pointBalanceRepository.findByMemberId(memberId)!!
        balance shouldNotBe null
        balance.balance shouldBe BigDecimal("300.00")

        // 포인트 사용이 하나 생성 되어야 함
        val pointUsages = pointUsageRepository.findAll()
        pointUsages.size shouldBe 1
        val pointUsage = pointUsages[0]

        pointUsage.memberId shouldBe memberId
        pointUsage.orderNumber shouldBe "ORDER_1234"
        pointUsage.usedAmount shouldBe BigDecimal("1200.00")
        pointUsage.totalCancelledAmount shouldBe BigDecimal("0")
        pointUsage.usedAt shouldNotBe null

        // 사용 상세 내역이 적립이 2건 있어야함
        val usageDetails = pointUsageDetailRepository.findAll()
        usageDetails.size shouldBe 2
        // 첫 번째는 관리자 수기 적립 건
        usageDetails[0].pointEarning.id shouldBe adminManualEarning.id
        usageDetails[0].pointUsage.id shouldBe pointUsage.id
        usageDetails[0].usedAmount shouldBe BigDecimal("1000.00")

        // 두 번째는 주문 적립 건
        usageDetails[1].pointEarning.id shouldBe orderEarning.id
        usageDetails[1].pointUsage.id shouldBe pointUsage.id
        usageDetails[1].usedAmount shouldBe BigDecimal("200.00") // 사용된 금액은 200원
    }

    @Test
    @DisplayName("포인트 사용 취소 테스트")
    @Transactional
    fun testCancelUsedPoint() {
        // given
        val memberId = 1L

        val pointEarnRequest1 = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ADMIN_MANUAL,
            amount = BigDecimal("1000.00"),
        )

        val pointEarnRequest2 = PointEarnRequest(
            memberId = memberId,
            earningType = PointEarningType.ORDER,
            amount = BigDecimal("500.00"),
        )

        // 포인트 적립 1000원
        pointService.earnPoint(pointEarnRequest1)
        // 포인트 적립 500원
        pointService.earnPoint(pointEarnRequest2)

        // 포인트 사용 1200원
        val pointUsageRequest = PointUsageRequest(
            memberId = memberId,
            orderNumber = "ORDER_1234",
            useAmount = BigDecimal("1200.00"),
        )
        val usageId = pointService.usePoint(pointUsageRequest)

        // when
        // 포인트 사용 취소 1100원
        pointService.cancelUsedPoint(usageId = usageId, cancelAmount = BigDecimal("1100.00"))

        // then
        // 포인트 사용 건이 취소되어야 함
        val pointUsage = pointUsageRepository.findById(usageId).get()
        pointUsage.totalCancelledAmount shouldBe BigDecimal("1100.00") // 취소된 금액
        pointUsage.usedAmount shouldBe BigDecimal("1200.00") // 원래 사용

        // 포인트 사용 취소대한 내역이 있어야 함
        val usageCancelled = pointUsageCancelledRepository.findAll()[0]
        usageCancelled.memberId shouldBe memberId
        usageCancelled.originalPointUsage.id shouldBe pointUsage.id
        usageCancelled.cancelAmount shouldBe BigDecimal("1100.00")

        // 포인트 적립이 다시 복원되어야 함
        val earnings = pointEarningRepository.findAll()
        earnings.size shouldBe 2
        val adminManualEarning = earnings.find { it.earningType == PointEarningType.ADMIN_MANUAL }!!
        adminManualEarning.originalAmount shouldBe BigDecimal("1000.00") // 원래 금액
        adminManualEarning.availableAmount shouldBe BigDecimal("1000.00") // 취소로 인해 복원됨

        val orderEarning = earnings.find { it.earningType == PointEarningType.ORDER }!!
        orderEarning.originalAmount shouldBe BigDecimal("500.00") // 원래 금액
        orderEarning.availableAmount shouldBe BigDecimal("400.00") // 취소로 인해 복원됨

        // 포인트 잔액이 업데이트 되어야 함
        val balance = pointBalanceRepository.findByMemberId(memberId)!!
        balance shouldNotBe null
        balance.memberId shouldBe memberId
        balance.balance shouldBe BigDecimal("1400.00") // 1000 + 400 = 1400
    }

    @Test
    @DisplayName("적립 건 만료 후 사용 취소 시, 신규 적립으로 처리되어야 한다")
    @Transactional
    fun testCancelUsedPoint_WhenEarningIsExpired() {
        // ----------------------------------------------------
        // [GIVEN] 데이터를 수동으로 준비
        // ----------------------------------------------------
        val memberId = 1L
        val today = LocalDate.now()

        // 어제 만료된 적립 건(A)을 수동으로 생성
        val expiredEarning = pointEarningRepository.save(
            PointEarning(
                memberId = memberId,
                earningType = PointEarningType.ADMIN_MANUAL,
                originalAmount = BigDecimal("1000.00"),
                availableAmount = BigDecimal("0.00"), // 이미 1000원 사용된 상태로 설정
                expirationDate = today.minusDays(1), // 검증을 우회하고 '만료일' 설정
            ),
        )
        // 만료되지 않은 적립 건(B) 생성
        val activeEarning = pointEarningRepository.save(
            PointEarning(
                memberId = memberId,
                earningType = PointEarningType.ORDER,
                originalAmount = BigDecimal("500.00"),
                availableAmount = BigDecimal("300.00"), // 이미 200원 사용된 상태로 설정
                expirationDate = today.plusDays(30),
            ),
        )

        // 총 잔액(PointBalance)을 수동으로 300원으로 설정
        // (A:1000 + B:500 적립 후, 1200 사용 = 300 남음)
        val balance = pointBalanceRepository.save(
            PointBalance(memberId = memberId),
        )
        balance.adjustBalance(BigDecimal("300.00"))

        // '사용 내역(Usage)'을 수동으로 생성 (1200원 사용)
        val pointUsage = pointUsageRepository.save(
            PointUsage.create(
                memberId = memberId,
                orderNumber = "ORDER_1234",
                useAmount = BigDecimal("1200.00"),
            ),
        )

        // '사용 상세(UsageDetail)'를 수동으로 생성
        // (A에서 1000원, B에서 200원 사용)
        pointUsageDetailRepository.saveAll(
            listOf(
                PointUsageDetail.create(pointUsage, expiredEarning, BigDecimal("1000.00")),
                PointUsageDetail.create(pointUsage, activeEarning, BigDecimal("200.00")),
            ),
        )

        // ----------------------------------------------------
        // [WHEN] 1100원 사용 취소 (A:1000, B:100)
        // ----------------------------------------------------
        pointService.cancelUsedPoint(usageId = pointUsage.id, cancelAmount = BigDecimal("1100.00"))

        // ----------------------------------------------------
        // [THEN]
        // ----------------------------------------------------
        val allEarnings = pointEarningRepository.findAll()
        allEarnings.size shouldBe 3 // A, B, 그리고 신규(E)

        // 1. A (만료됨) -> 1000원 복원 시도 -> 만료된 것이라 잔액 0 그대로
        val earningA = allEarnings.find { it.id == expiredEarning.id }!!
        earningA.availableAmount shouldBe BigDecimal("0.00")

        // 2. B (활성) -> 100원 복원 시도 -> 성공. (잔액 300 -> 400)
        val earningB = allEarnings.find { it.id == activeEarning.id }!!
        earningB.availableAmount shouldBe BigDecimal("400.00") // 300 + 100

        // 3. E (신규) -> 1000원(A가 만료되어) 신규 적립됨
        val earningE = allEarnings.find { it.earningType == PointEarningType.USAGE_CANCEL }!!
        earningE.availableAmount shouldBe BigDecimal("1000.00")
        earningE.expirationDate shouldBe today.plusDays(365L) // 기본 365일

        // 4. 총 잔액: (A: 0) + (B: 400) + (E: 1000) = 1400
        balance.balance shouldBe BigDecimal("1400.00")
    }
}
