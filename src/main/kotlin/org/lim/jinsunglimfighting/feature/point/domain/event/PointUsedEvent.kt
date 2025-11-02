package org.lim.jinsunglimfighting.feature.point.domain.event

import java.math.BigDecimal
import java.time.LocalDateTime

data class PointUsedEvent(
    val usageId: Long,
    val memberId: Long,
    val usedAmount: BigDecimal,
    val usedAt: LocalDateTime,
)
