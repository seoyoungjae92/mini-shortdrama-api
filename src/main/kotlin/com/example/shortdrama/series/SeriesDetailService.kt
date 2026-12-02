package com.example.shortdrama.series

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.toList
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

data class SeriesDetail(
    val series: Series,
    val episodes: List<Episode>,
    val watchHistory: List<WatchHistory>,
)

@Service
class SeriesDetailService(
    private val seriesRepository: SeriesRepository,
    private val episodeRepository: EpisodeRepository,
    private val watchHistoryRepository: WatchHistoryRepository,
) {
    suspend fun getDetail(seriesId: Long, userId: Long): SeriesDetail {
        val series = seriesRepository.findById(seriesId) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        // coroutineScope: 회차 목록(필수)이 실패하면 시청 기록 조회도 같이 취소하고 예외를 올린다.
        return coroutineScope {
            val episodes = async { episodeRepository.findBySeriesIdOrderByEpisodeNo(seriesId).toList() }
            // 시청 기록은 부가 정보라 실패를 async 안에서 삼킨다. 예외가 스코프로 안 나가니 supervisorScope가 필요 없다.
            val history = async {
                try {
                    watchHistoryRepository.findByUserIdAndSeriesId(userId, seriesId).toList()
                } catch (e: CancellationException) {
                    throw e // 취소까지 삼키면 회차 실패 시 이 코루틴이 안 멈춘다 (runCatching을 안 쓴 이유)
                } catch (e: Exception) {
                    emptyList()
                }
            }
            SeriesDetail(series, episodes.await(), history.await())
        }
    }
}
