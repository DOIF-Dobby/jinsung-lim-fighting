package org.lim.jinsunglimfighting.feature.point.api

import org.lim.jinsunglimfighting.feature.point.application.dto.PointEarnRequest
import org.lim.jinsunglimfighting.feature.point.application.dto.PointUsageCancelRequest
import org.lim.jinsunglimfighting.feature.point.application.dto.PointUsageRequest
import org.lim.jinsunglimfighting.feature.point.application.service.PointService
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class PointController(
    private val pointService: PointService,
) {

    /**
     * 포인트 적립 API
     */
    @PostMapping("/api/point/earn")
    fun earnPoint(
        @RequestBody request: PointEarnRequest,
    ) {
        pointService.earnPoint(request)
    }

    /**
     * 포인트 적립 취소 API
     */
    @PostMapping("/api/point/earn/{earningId}/cancel")
    fun cancelEarnPoint(
        @PathVariable earningId: Long,
    ) {
        pointService.cancelEarnedPoint(earningId)
    }

    /**
     * 포인트 사용 API
     */
    @PostMapping("/api/point/use")
    fun usePoint(
        @RequestBody request: PointUsageRequest,
    ) {
        pointService.usePoint(request)
    }

    /**
     * 포인트 사용 취소 API
     */
    @PostMapping("/api/point/use/{usageId}/cancel")
    fun cancelUsedPoint(
        @PathVariable usageId: Long,
        @RequestBody request: PointUsageCancelRequest,
    ) {
        pointService.cancelUsedPoint(usageId, request.cancelAmount)
    }
}
