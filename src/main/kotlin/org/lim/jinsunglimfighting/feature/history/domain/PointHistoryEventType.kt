package org.lim.jinsunglimfighting.feature.history.domain

enum class PointHistoryEventType(
    val description: String,
) {

    EARN("적립"),
    USE("사용"),
    EARN_CANCEL("적립 취소"),
    USE_CANCEL("사용 취소"),
    EXPIRE("만료"),
}
