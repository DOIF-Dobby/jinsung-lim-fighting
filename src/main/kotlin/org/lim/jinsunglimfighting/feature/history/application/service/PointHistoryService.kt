package org.lim.jinsunglimfighting.feature.history.application.service

import org.lim.jinsunglimfighting.feature.history.application.dto.PointHistoryResponse
import org.lim.jinsunglimfighting.feature.history.domain.PointHistoryRepository
import org.springframework.stereotype.Service

@Service
class PointHistoryService(
    private val pointHistoryRepository: PointHistoryRepository,
) {

    /**
     * 포인트 내역 조회
     */
    fun getPointHistory(memberId: Long): List<PointHistoryResponse> {
        return pointHistoryRepository
            .findByMemberId(memberId)
            .map { PointHistoryResponse.from(it) }
    }
}
