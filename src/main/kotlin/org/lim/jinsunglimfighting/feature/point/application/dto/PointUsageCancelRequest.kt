package org.lim.jinsunglimfighting.feature.point.application.dto

import java.math.BigDecimal

data class PointUsageCancelRequest(
    val cancelAmount: BigDecimal,
)
