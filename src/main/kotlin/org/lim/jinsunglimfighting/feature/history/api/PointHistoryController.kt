package org.lim.jinsunglimfighting.feature.history.api

import org.lim.jinsunglimfighting.feature.history.application.dto.PointHistoryResponse
import org.lim.jinsunglimfighting.feature.history.application.service.PointHistoryService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class PointHistoryController(
    private val pointHistoryService: PointHistoryService,
) {

    /**
     * 포인트 내역 조회 API
     */
    @GetMapping("/api/point-history/{memberId}")
    fun getPointHistory(
        @PathVariable memberId: Long,
    ): List<PointHistoryResponse> {
        return pointHistoryService.getPointHistory(memberId)
    }
}
