package org.lim.jinsunglimfighting.feature.point.domain.event

import org.lim.jinsunglimfighting.feature.point.domain.earning.PointEarningType
import java.math.BigDecimal
import java.time.LocalDateTime

data class PointEarnedEvent(
    val earningId: Long,
    val memberId: Long,
    val amount: BigDecimal,
    val earningType: PointEarningType,
    val earnedAt: LocalDateTime,
)
