package org.lim.jinsunglimfighting.feature.point.application.dto

import java.math.BigDecimal

data class PointUsageRequest(
    val memberId: Long,
    val orderNumber: String,
    val useAmount: BigDecimal,
)
