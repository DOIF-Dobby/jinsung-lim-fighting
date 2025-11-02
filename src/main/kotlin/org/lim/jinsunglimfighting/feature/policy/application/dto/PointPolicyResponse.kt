package org.lim.jinsunglimfighting.feature.policy.application.dto

import org.lim.jinsunglimfighting.feature.policy.domain.PolicyKeyType

data class PointPolicyResponse(
    val policyId: Long,
    val policyKey: PolicyKeyType,
    val policyValue: String,
    val description: String,
)
