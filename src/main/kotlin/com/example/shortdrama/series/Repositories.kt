package com.example.shortdrama.series

import kotlinx.coroutines.flow.Flow
import org.springframework.data.repository.kotlin.CoroutineCrudRepository

// CoroutineCrudRepository: findById가 suspend fun, 여러 건은 Flow로 돌려준다 (JPA의 Optional/List 대신).
interface SeriesRepository : CoroutineCrudRepository<Series, Long>

interface EpisodeRepository : CoroutineCrudRepository<Episode, Long> {
    fun findBySeriesIdOrderByEpisodeNo(seriesId: Long): Flow<Episode>
}

interface WatchHistoryRepository : CoroutineCrudRepository<WatchHistory, Long> {
    fun findByUserIdAndSeriesId(userId: Long, seriesId: Long): Flow<WatchHistory>
}
