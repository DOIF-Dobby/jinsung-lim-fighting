package org.lim.jinsunglimfighting.feature.point.application.dto

import org.lim.jinsunglimfighting.feature.point.domain.earning.PointEarningType
import java.math.BigDecimal
import java.time.LocalDate

data class PointEarnRequest(
    val memberId: Long,
    val earningType: PointEarningType,
    val amount: BigDecimal,
    val expirationDate: LocalDate? = null,
)
