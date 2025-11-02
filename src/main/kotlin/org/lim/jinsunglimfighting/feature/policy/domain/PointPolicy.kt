package org.lim.jinsunglimfighting.feature.policy.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import org.lim.jinsunglimfighting.shared.data.BaseEntity

@Entity
class PointPolicy(
    @Enumerated(EnumType.STRING)
    @Column(name = "policy_key", nullable = false, unique = true)
    val policyKey: PolicyKeyType,

    @Column(name = "policy_value", nullable = false)
    val policyValue: String,

    @Column(name = "description", nullable = false)
    val description: String = policyKey.description,
) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    val id: Long = 0L
}
