package org.lim.jinsunglimfighting.feature.history.domain

import org.springframework.data.jpa.repository.JpaRepository

interface PointHistoryRepository : JpaRepository<PointHistory, Long>
