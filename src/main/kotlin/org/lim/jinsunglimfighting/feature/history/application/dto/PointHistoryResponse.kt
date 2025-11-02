package org.lim.jinsunglimfighting.feature.history.application.dto

import org.lim.jinsunglimfighting.feature.history.domain.PointHistory
import java.math.BigDecimal
import java.time.LocalDateTime

data class PointHistoryResponse(
    val historyId: Long,
    val memberId: Long,
    val eventDt: LocalDateTime,
    val eventType: String,
    val amount: BigDecimal,
    val relatedId: Long,
    val description: String,
) {

    companion object {

        fun from(history: PointHistory) =
            history.run {
                PointHistoryResponse(
                    historyId = id,
                    memberId = memberId,
                    eventDt = eventDt,
                    eventType = eventType.name,
                    amount = amount,
                    relatedId = relatedId,
                    description = description,
                )
            }
    }
}
