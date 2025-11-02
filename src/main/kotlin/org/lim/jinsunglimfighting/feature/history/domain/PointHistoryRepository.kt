package org.lim.jinsunglimfighting.feature.history.domain

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface PointHistoryRepository : JpaRepository<PointHistory, Long> {

    @Query(
        """
        SELECT ph
        FROM PointHistory ph
        WHERE ph.memberId = :memberId
        ORDER BY ph.eventDt DESC
    """,
    )
    fun findByMemberId(memberId: Long): List<PointHistory>
}
