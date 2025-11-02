package org.lim.jinsunglimfighting.feature.point.application.service

import org.lim.jinsunglimfighting.feature.point.application.dto.PointEarnRequest
import org.lim.jinsunglimfighting.feature.point.application.dto.PointUsageRequest
import org.lim.jinsunglimfighting.feature.point.domain.balance.PointBalance
import org.lim.jinsunglimfighting.feature.point.domain.balance.PointBalanceRepository
import org.lim.jinsunglimfighting.feature.point.domain.earning.PointEarning
import org.lim.jinsunglimfighting.feature.point.domain.earning.PointEarningRepository
import org.lim.jinsunglimfighting.feature.point.domain.earning.PointEarningType
import org.lim.jinsunglimfighting.feature.point.domain.event.PointEarnCancelledEvent
import org.lim.jinsunglimfighting.feature.point.domain.event.PointEarnedEvent
import org.lim.jinsunglimfighting.feature.point.domain.event.PointUseCancelledEvent
import org.lim.jinsunglimfighting.feature.point.domain.event.PointUsedEvent
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsage
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsageCancelled
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsageCancelledRepository
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsageDetail
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsageDetailRepository
import org.lim.jinsunglimfighting.feature.point.domain.usage.PointUsageRepository
import org.lim.jinsunglimfighting.feature.policy.application.service.PointPolicyService
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class PointService(
    private val pointEarningRepository: PointEarningRepository,
    private val pointBalanceRepository: PointBalanceRepository,
    private val pointPolicyService: PointPolicyService,
    private val pointUsageRepository: PointUsageRepository,
    private val pointUsageDetailRepository: PointUsageDetailRepository,
    private val eventPublisher: ApplicationEventPublisher,
    private val pointUsageCancelledRepository: PointUsageCancelledRepository,
) {

    /**
     * 포인트 적립
     *
     * - 포인트 정책에 따라 1회 최대 적립 가능 포인트를 초과할 수 없음
     * - 회원별 보유 가능한 최대 포인트를 초과할 수 없음
     * - 현재 회원의 포인트 잔액이 없으면 새로 생성
     * - 포인트 적립 생성
     * - 잔액 갱신
     * - 포인트 적립 이벤트 발행
     */
    @Transactional
    fun earnPoint(request: PointEarnRequest): Long {
        // 포인트 정책 조회
        // 1회 최대 적립 가능 포인트
        val maxEarnPerTransactionValue = pointPolicyService.getMaxEarnPerTransactionValue()
        if (request.amount > maxEarnPerTransactionValue) {
            throw IllegalArgumentException("1회 최대 적립 가능 포인트를 초과했습니다.")
        }

        // 현재 회원의 포인트 잔액 조회, 없으면 새로 생성
        val pointBalanceOfMember = pointBalanceRepository.findByMemberId(request.memberId)
            ?: pointBalanceRepository.save(
                PointBalance(memberId = request.memberId),
            )

        // 회원별 보유 가능한 최대 포인트
        val maxBalancePerMemberValue = pointPolicyService.getMaxBalancePerMemberValue()

        // (현재 포인트 잔액 + 새로 적립하려는 포인트)가
        // 최대 보유 가능 포인트를 초과하는지 검증
        if (pointBalanceOfMember.balance + request.amount > maxBalancePerMemberValue) {
            throw IllegalArgumentException("회원별 보유 가능한 최대 포인트를 초과했습니다.")
        }

        // 포인트 적립 생성
        val pointEarning = PointEarning.create(
            memberId = request.memberId,
            earningType = request.earningType,
            amount = request.amount,
            expirationDateInput = request.expirationDate,
        )
        val savedPointEarning = pointEarningRepository.save(pointEarning)

        // 잔액 갱신
        pointBalanceOfMember.adjustBalance(request.amount)

        // 포인트 적립 이벤트 발행
        eventPublisher.publishEvent(
            PointEarnedEvent(
                earningId = savedPointEarning.id,
                memberId = savedPointEarning.memberId,
                amount = savedPointEarning.originalAmount,
                earningType = savedPointEarning.earningType,
                earnedAt = savedPointEarning.earnedAt,
            ),
        )

        return savedPointEarning.id
    }

    /**
     * 포인트 적립 취소
     * - 적립 건 조회, 없으면 예외 발생
     * - 회원의 포인트 잔액 조회, 없으면 예외 발생
     * - 적립 건 취소, 만약 적립금이 이미 사용된 경우 예외 발생
     * - 잔액 갱신
     * - 포인트 적립 취소 이벤트 발행
     */
    @Transactional
    fun cancelEarnedPoint(earningId: Long) {
        // 적립 건 조회
        val pointEarning = pointEarningRepository.findByIdOrNull(earningId)
            ?: throw IllegalArgumentException("해당 포인트 적립이 존재하지 않습니다.")

        val pointBalance = pointBalanceRepository.findByMemberId(pointEarning.memberId)
            ?: throw IllegalArgumentException("해당 회원의 포인트 잔액이 존재하지 않습니다.")

        // 적립 건 취소
        pointEarning.cancel()

        // 잔액 갱신
        pointBalance.adjustBalance(pointEarning.originalAmount.negate())

        // 포인트 적립 취소 이벤트 발행
        eventPublisher.publishEvent(
            PointEarnCancelledEvent(
                earningId = pointEarning.id,
                memberId = pointEarning.memberId,
                cancelledAmount = pointEarning.originalAmount,
                cancelledAt = LocalDateTime.now(),
            ),
        )
    }

    /**
     * 포인트 사용
     *
     * - 사용하려는 금액이 1원 이상인지 검증
     * - 회원의 포인트 잔액 조회, 없으면 예외 발생
     * - 사용하려는 금액이 현재 잔액보다 큰지 검증
     * - 사용 가능한 포인트 적립 건 조회 (관리자 수동 지급 건, 만료일이 가장 빠른 건 순으로 정렬)
     * - 정렬된 적립 건에서 순차적으로 포인트 차감
     * - 사용 상세(Detail) 내역 생성 (어떤 적립금(Earning)이 어떤 사용(Usage)에 쓰였는지 추적)
     * - 잔액 불일치 검사 (사용 가능한 포인트가 부족한 경우 예외 발생)
     * - '사용 상세' 내역 일괄 저장
     * - 회원 총 잔액 갱신
     * - 포인트 사용 이벤트 발행
     */
    @Transactional
    fun usePoint(request: PointUsageRequest): Long {
        // 금액 검증
        if (request.useAmount < BigDecimal.ONE) {
            throw IllegalArgumentException("사용할 금액은 1원 이상이어야 합니다.")
        }

        // 회원의 포인트 조회
        val pointBalance = pointBalanceRepository.findByMemberId(request.memberId)
            ?: throw IllegalArgumentException("해당 회원의 포인트 잔액이 존재하지 않습니다.")

        // 사용하려는 포인트가 현재 잔액보다 큰지 검증
        if (request.useAmount > pointBalance.balance) {
            throw IllegalArgumentException("사용하려는 포인트가 현재 잔액보다 큽니다.")
        }

        // 사용 가능한 포인트 적립 건 조회 (순서: 관리자 수동 지급 건, 만료일이 가장 빠른 건 순으로)
        val availablePointEarnings = pointEarningRepository.findAvailablePointEarnings(memberId = request.memberId)

        // 포인트 사용 엔티티 생성
        val pointUsage = pointUsageRepository.save(
            PointUsage.create(
                memberId = request.memberId,
                orderNumber = request.orderNumber,
                useAmount = request.useAmount,
            ),
        )

        // 정렬된 적립 건에서 순차적으로 포인트 차감
        var remainingAmountToUse = request.useAmount
        val usageDetailsToSave = mutableListOf<PointUsageDetail>()

        for (pointEarning in availablePointEarnings) {
            if (remainingAmountToUse <= BigDecimal.ZERO) {
                break // 사용할 금액을 모두 차감 완료
            }

            val amountToDeduct: BigDecimal

            // 해당 적립 건의 사용 가능한 금액이 처리해야할 금액보다 크거나 같으면
            if (pointEarning.availableAmount >= remainingAmountToUse) {
                // 이 적립 건으로 남은 금액 모두 충당 가능
                amountToDeduct = remainingAmountToUse
                remainingAmountToUse = BigDecimal.ZERO
            } else {
                // 이 적립 건을 모두 사용해도 부족함
                amountToDeduct = pointEarning.availableAmount
                remainingAmountToUse -= pointEarning.availableAmount
            }

            // 적립 건의 잔액 차감
            pointEarning.deduct(amountToDeduct)

            // 5-2. '사용 상세(Detail)' 내역 생성 (어떤 적립금(Earning)이 어떤 사용(Usage)에 쓰였는지 추적)
            usageDetailsToSave.add(
                PointUsageDetail.create(
                    pointUsage = pointUsage,
                    pointEarning = pointEarning,
                    usedAmount = amountToDeduct,
                ),
            )
        }

        // 잔액 불일치 검사
        if (remainingAmountToUse > BigDecimal.ZERO) {
            throw IllegalStateException("사용 가능한 포인트가 부족합니다. (잔액 동기화 오류)")
        }

        // '사용 상세' 내역 일괄 저장
        pointUsageDetailRepository.saveAll(usageDetailsToSave)

        // 회원 총 잔액 갱신
        pointBalance.adjustBalance(request.useAmount.negate()) // (음수 값을 전달하여 차감)

        // 포인트 사용 이벤트 발행
        eventPublisher.publishEvent(
            PointUsedEvent(
                usageId = pointUsage.id,
                memberId = pointUsage.memberId,
                usedAmount = pointUsage.usedAmount,
                usedAt = pointUsage.usedAt,
            ),
        )

        return pointUsage.id
    }

    /**
     * 포인트 사용 취소
     * - 사용 건 조회, 없으면 예외 발생
     * - 취소 금액 검증 (1원 이상인지, 사용 금액보다 크지 않은지)
     * - 사용 상세 내역 조회 (어떤 적립금(Earning)이 어떤 사용(Usage)에 쓰였는지 추적)
     * - 사용 상세 내역에서 취소 가능한 금액을 순차적으로 복원
     *   - 만료된 적립금은 새로 적립 건 생성
     *   - 만료되지 않은 적립금은 잔액 복원
     * - 사용 건 취소
     * - 포인트 잔액 갱신
     * - 사용 취소 행위(PointUsageCancelled) 생성
     * - 포인트 사용 취소 이벤트 발행
     */
    @Transactional
    fun cancelUsedPoint(usageId: Long, cancelAmount: BigDecimal) {
        // 사용 건 조회
        val pointUsage = pointUsageRepository.findByIdOrNull(usageId)
            ?: throw IllegalArgumentException("해당 포인트 사용이 존재하지 않습니다.")

        // 취소 금액 검증
        if (cancelAmount <= BigDecimal.ZERO) {
            throw IllegalArgumentException("취소할 금액은 1원 이상이어야 합니다.")
        }

        // 취소 금액이 사용 금액보다 크면 예외 발생
        val remainingCancellableAmount = pointUsage.usedAmount - pointUsage.totalCancelledAmount
        if (cancelAmount > remainingCancellableAmount) {
            throw IllegalArgumentException(
                "취소 요청 금액이 취소 가능한 잔액($remainingCancellableAmount)보다 큽니다.",
            )
        }

        // 사용 상세 내역 조회
        val usageDetails = pointUsageDetailRepository.findByPointUsage(pointUsage)

        var currentOffset = pointUsage.totalCancelledAmount // 이미 취소된 금액 (오프셋)
        var remainingCancelAmount = cancelAmount // 이번에 취소할 금액
        val today = LocalDate.now()

        for (detail in usageDetails) {
            if (remainingCancelAmount <= BigDecimal.ZERO) {
                break // 더 이상 취소할 금액이 없음
            }

            // 이 detail에서 이미 처리된(건너뛸) 금액 계산
            // (예: A:1000, currentOffset: 500) -> skipAmount = 500
            // (예: A:1000, currentOffset: 1200) -> skipAmount = 1000
            val skipAmount = currentOffset.min(detail.usedAmount)
            currentOffset -= skipAmount

            // 이 detail에서 실제 복원 가능한 최대 금액
            val availableToRestoreInDetail = detail.usedAmount - skipAmount
            if (availableToRestoreInDetail <= BigDecimal.ZERO) {
                continue // 이 detail은 이미 모두 취소됨
            }

            // 이 detail에서 이번에 실제 복원할 금액
            val amountToRestore = remainingCancelAmount.min(availableToRestoreInDetail)

            val earningToRestore = detail.pointEarning

            // 만료일 검증
            if (earningToRestore.expirationDate < today) {
                // [Case 1] 만료됨: 포인트 적립 건 생성
                // 만료된 적립금은 복원할 수 없으므로 새로운 적립 건 생성
                // 사용 취소로 인한 포인트 복원은 포인트 정책에 상관 없이 새로 등록한다. (회원 별 최대 보유 포인트 제한, 1회 최대 적립 가능 포인트 제한 등은 적용되지 않음)
                val pointEarning = PointEarning.create(
                    memberId = pointUsage.memberId,
                    earningType = PointEarningType.USAGE_CANCEL,
                    amount = amountToRestore,
                    expirationDateInput = null, // 만료일은 null로 설정하여 기본값(1년 후) 사용
                )
                val savedPointEarning = pointEarningRepository.save(pointEarning)

                // 포인트 적립 이벤트 발행
                eventPublisher.publishEvent(
                    PointEarnedEvent(
                        earningId = savedPointEarning.id,
                        memberId = savedPointEarning.memberId,
                        amount = savedPointEarning.originalAmount,
                        earningType = savedPointEarning.earningType,
                        earnedAt = savedPointEarning.earnedAt,
                    ),
                )
            } else {
                // [Case 2] 만료 안 됨: 잔액 복원
                earningToRestore.restore(amountToRestore)
            }

            remainingCancelAmount -= amountToRestore
        }

        // PointUsage 사용 취소
        pointUsage.cancelUsage(cancelAmount = cancelAmount)

        // PointBalance 갱신
        val balance = pointBalanceRepository.findByMemberId(pointUsage.memberId)
            ?: throw IllegalStateException("잔액 정보가 없습니다.")

        balance.adjustBalance(cancelAmount) // 잔액 증가

        // 사용 취소 행위(PointUsageCancelled) 생성
        val pointUsageCancelled = pointUsageCancelledRepository.save(
            PointUsageCancelled.create(
                memberId = pointUsage.memberId,
                originalPointUsage = pointUsage,
                cancelAmount = cancelAmount,
            ),
        )

        // 포인트 사용 취소 이벤트 발행
        eventPublisher.publishEvent(
            PointUseCancelledEvent(
                cancelId = pointUsageCancelled.id,
                memberId = pointUsageCancelled.memberId,
                cancelledAmount = pointUsageCancelled.cancelAmount,
                cancelledAt = pointUsageCancelled.cancelledAt,
            ),
        )
    }
}
