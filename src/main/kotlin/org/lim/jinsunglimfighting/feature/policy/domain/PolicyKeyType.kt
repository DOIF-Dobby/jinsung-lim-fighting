package org.lim.jinsunglimfighting.feature.policy.domain

enum class PolicyKeyType(
    val description: String,
) {

    MAX_EARN_PER_TRANSACTION("1회 최대 적립 가능 포인트"),
    MAX_BALANCE_PER_MEMBER("회원별 보유 가능한 최대 포인트"),
}
