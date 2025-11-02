package org.lim.jinsunglimfighting.feature.point.domain.usage

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface PointUsageDetailRepository : JpaRepository<PointUsageDetail, Long> {

    @Query(
        """
        SELECT pud
        FROM PointUsageDetail pud
        JOIN FETCH pud.pointUsage pu
        JOIN FETCH pud.pointEarning pe
        WHERE pud.pointUsage = :usage
        ORDER BY pud.id
    """,
    )
    fun findByPointUsage(usage: PointUsage): List<PointUsageDetail>
}
