package org.lim.jinsunglimfighting.feature.point.domain.balance

import org.springframework.data.jpa.repository.JpaRepository

interface PointBalanceRepository : JpaRepository<PointBalance, Long> {

    fun findByMemberId(memberId: Long): PointBalance?
}
