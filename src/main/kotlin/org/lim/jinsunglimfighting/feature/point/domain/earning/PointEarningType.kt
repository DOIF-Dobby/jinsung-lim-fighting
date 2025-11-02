package org.lim.jinsunglimfighting.feature.point.domain.earning

enum class PointEarningType(
    val description: String,
) {

    ADMIN_MANUAL("관리자 수동 적립"),
    ORDER("주문 적립"),
    USAGE_CANCEL("사용 취소로 인한 적립"),
}
