package org.lim.jinsunglimfighting.feature.point.domain.earning

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface PointEarningRepository : JpaRepository<PointEarning, Long> {

    @Query(
        """
        select pe
        from PointEarning pe
        where pe.memberId = :memberId
        and pe._availableAmount > 0
        and pe.expirationDate >= current_date
        order by case when pe.earningType = 'ADMIN_MANUAL' then 1 else 2 end,
                 pe.expirationDate asc
        """,
    )
    fun findAvailablePointEarnings(memberId: Long): List<PointEarning>
}
