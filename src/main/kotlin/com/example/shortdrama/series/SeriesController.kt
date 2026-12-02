package com.example.shortdrama.series

import kotlinx.coroutines.flow.toList
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/series")
class SeriesController(
    private val seriesRepository: SeriesRepository,
    private val episodeRepository: EpisodeRepository,
    private val seriesDetailService: SeriesDetailService,
) {
    @GetMapping
    suspend fun list(): List<Series> = seriesRepository.findAll().toList()

    @GetMapping("/{seriesId}/episodes")
    suspend fun episodes(@PathVariable seriesId: Long): List<Episode> {
        if (!seriesRepository.existsById(seriesId)) throw ResponseStatusException(HttpStatus.NOT_FOUND)
        return episodeRepository.findBySeriesIdOrderByEpisodeNo(seriesId).toList()
    }

    // shortcut: 인증 대신 X-User-Id 헤더로 사용자를 받는다, 인증을 붙일 때 SecurityContext에서 꺼내도록 바꾼다
    @GetMapping("/{seriesId}")
    suspend fun detail(@PathVariable seriesId: Long, @RequestHeader("X-User-Id") userId: Long): SeriesDetail =
        seriesDetailService.getDetail(seriesId, userId)
}
