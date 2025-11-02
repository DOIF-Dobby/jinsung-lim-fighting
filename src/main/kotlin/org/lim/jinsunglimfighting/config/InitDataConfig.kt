package org.lim.jinsunglimfighting.config

import org.lim.jinsunglimfighting.feature.policy.domain.PointPolicy
import org.lim.jinsunglimfighting.feature.policy.domain.PointPolicyRepository
import org.lim.jinsunglimfighting.feature.policy.domain.PolicyKeyType
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.ApplicationListener
import org.springframework.context.annotation.Configuration

@Configuration
class InitDataConfig(
    private val pointPolicyRepository: PointPolicyRepository,
) : ApplicationListener<ApplicationReadyEvent> {

    override fun onApplicationEvent(event: ApplicationReadyEvent) {
        val policies = listOf(
            PointPolicy(
                policyKey = PolicyKeyType.MAX_EARN_PER_TRANSACTION,
                policyValue = "100000",
            ),
            PointPolicy(
                policyKey = PolicyKeyType.MAX_BALANCE_PER_MEMBER,
                policyValue = "1000000",
            ),
        )

        pointPolicyRepository.saveAll(policies)
    }
}
