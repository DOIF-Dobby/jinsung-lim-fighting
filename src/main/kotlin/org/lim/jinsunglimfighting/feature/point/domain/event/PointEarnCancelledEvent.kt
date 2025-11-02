package org.lim.jinsunglimfighting.feature.point.domain.event

import java.math.BigDecimal
import java.time.LocalDateTime

data class PointEarnCancelledEvent(
    val earningId: Long,
    val memberId: Long,
    val cancelledAmount: BigDecimal,
    val cancelledAt: LocalDateTime,
)
