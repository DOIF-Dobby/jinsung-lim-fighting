package org.lim.jinsunglimfighting.feature.history.application.event

import org.lim.jinsunglimfighting.feature.history.domain.PointHistory
import org.lim.jinsunglimfighting.feature.history.domain.PointHistoryEventType
import org.lim.jinsunglimfighting.feature.history.domain.PointHistoryRepository
import org.lim.jinsunglimfighting.feature.point.domain.event.PointEarnCancelledEvent
import org.lim.jinsunglimfighting.feature.point.domain.event.PointEarnedEvent
import org.lim.jinsunglimfighting.feature.point.domain.event.PointUseCancelledEvent
import org.lim.jinsunglimfighting.feature.point.domain.event.PointUsedEvent
import org.lim.jinsunglimfighting.shared.logging.log
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

@Component
class PointHistoryEventListener(
    private val pointHistoryRepository: PointHistoryRepository,
) {

    /**
     * 포인트 적립 이벤트를 처리하여 포인트 이력에 저장합니다.
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun handlePointEarnedEvent(event: PointEarnedEvent) {
        log.info { "포인트 적립 이벤트: $event" }
        val pointHistory = PointHistory(
            memberId = event.memberId,
            eventDt = event.earnedAt,
            eventType = PointHistoryEventType.EARN,
            amount = event.amount,
            relatedId = event.earningId,
            description = event.earningType.description,
        )

        pointHistoryRepository.save(pointHistory)
    }

    /**
     * 포인트 적립 취소 이벤트를 처리하여 포인트 이력에 저장합니다.
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun handlePointEarnCancelledEvent(event: PointEarnCancelledEvent) {
        log.info { "포인트 적립 취소 이벤트: $event" }

        val pointHistory = PointHistory(
            memberId = event.memberId,
            eventDt = event.cancelledAt,
            eventType = PointHistoryEventType.EARN_CANCEL,
            amount = event.cancelledAmount.negate(),
            relatedId = event.earningId,
            description = "포인트 적립 취소",
        )

        pointHistoryRepository.save(pointHistory)
    }

    /**
     * 포인트 사용 이벤트를 처리하여 포인트 이력에 저장합니다.
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun handlePointUsedEvent(event: PointUsedEvent) {
        val pointHistory = PointHistory(
            memberId = event.memberId,
            eventDt = event.usedAt,
            eventType = PointHistoryEventType.USE,
            amount = event.usedAmount.negate(),
            relatedId = event.usageId,
            description = "포인트 사용",
        )

        pointHistoryRepository.save(pointHistory)
    }

    /**
     * 포인트 사용 취소 이벤트를 처리하여 포인트 이력에 저장합니다.
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun handlePointUseCancelledEvent(event: PointUseCancelledEvent) {
        log.info { "포인트 사용 취소 이벤트: $event" }

        val pointHistory = PointHistory(
            memberId = event.memberId,
            eventDt = event.cancelledAt,
            eventType = PointHistoryEventType.USE_CANCEL,
            amount = event.cancelledAmount,
            relatedId = event.cancelId,
            description = "포인트 사용 취소",
        )

        pointHistoryRepository.save(pointHistory)
    }
}
