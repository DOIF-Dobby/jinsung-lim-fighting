package org.lim.jinsunglimfighting.feature.policy.application.service

import org.lim.jinsunglimfighting.feature.policy.domain.PointPolicy
import org.lim.jinsunglimfighting.feature.policy.domain.PointPolicyRepository
import org.lim.jinsunglimfighting.feature.policy.domain.PolicyKeyType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class PointPolicyService(
    private val pointPolicyRepository: PointPolicyRepository,
) {

    /**
     * 포인트 정책 조회
     */
    @Transactional(readOnly = true)
    fun getPointPolicy(policyKey: PolicyKeyType): PointPolicy {
        return pointPolicyRepository.findByPolicyKey(policyKey)
            ?: throw IllegalArgumentException("해당 정책이 존재하지 않습니다. policyKey: $policyKey")
    }

    /**
     * 1회 최대 적립 가능 포인트 정책 값 조회
     */
    @Transactional(readOnly = true)
    fun getMaxEarnPerTransactionValue(): BigDecimal {
        val pointPolicy = getPointPolicy(PolicyKeyType.MAX_EARN_PER_TRANSACTION)
        return pointPolicy.policyValue.toBigDecimalOrNull()
            ?: throw IllegalStateException("정책 값(MAX_EARN_PER_TRANSACTION)이 올바른 숫자 형식이 아닙니다.")
    }

    /**
     * 회원별 보유 가능한 최대 포인트 정책 값 조회
     */
    @Transactional(readOnly = true)
    fun getMaxBalancePerMemberValue(): BigDecimal {
        val pointPolicy = getPointPolicy(PolicyKeyType.MAX_BALANCE_PER_MEMBER)
        return pointPolicy.policyValue.toBigDecimalOrNull()
            ?: throw IllegalStateException("정책 값(MAX_BALANCE_PER_MEMBER)이 올바른 숫자 형식이 아닙니다.")
    }
}
