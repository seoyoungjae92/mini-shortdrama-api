package com.example.shortdrama.series

import org.springframework.stereotype.Service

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
    // 직접 작성해 볼 부분. 규칙은 SeriesDetailServiceTest가 정한다.
    // 1) 작품이 없으면 404 (ResponseStatusException)
    // 2) 회차 목록과 내 시청 기록은 async로 동시에 조회
    // 3) 회차 목록 조회가 실패하면 상세 전체가 실패 (시청 기록 조회는 취소)
    // 4) 시청 기록 조회가 실패하면 빈 시청 기록으로 응답 (부가 정보라서)
    suspend fun getDetail(seriesId: Long, userId: Long): SeriesDetail {
        TODO("직접 작성")
    }
}
