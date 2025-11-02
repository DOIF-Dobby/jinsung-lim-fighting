package org.lim.jinsunglimfighting.feature.policy.domain

import org.springframework.data.jpa.repository.JpaRepository

interface PointPolicyRepository : JpaRepository<PointPolicy, Long> {

    fun findByPolicyKey(policyKey: PolicyKeyType): PointPolicy?
}
