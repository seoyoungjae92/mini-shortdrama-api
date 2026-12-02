package com.example.shortdrama.series

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.web.server.ResponseStatusException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// runTest는 가상 시간을 쓴다: delay(300)이 실제로 300ms를 기다리지 않고, currentTime만 300 늘어난다.
// 그래서 "두 조회가 각각 300ms"일 때 순차면 currentTime=600, 병렬이면 300으로 결정적으로 검증할 수 있다.
@SpringBootTest
class SeriesDetailServiceTest(
    @Autowired private val seriesRepository: SeriesRepository,
    @Autowired private val episodeRepository: EpisodeRepository,
    @Autowired private val watchHistoryRepository: WatchHistoryRepository,
) {
    // `by` 위임: 진짜 리포지토리를 감싸고 메서드 하나만 바꿔치기한다 (Java라면 Mockito spy를 쓸 자리).
    private fun episodes(slowMs: Long = 300, fail: Boolean = false, finished: (() -> Unit)? = null) =
        object : EpisodeRepository by episodeRepository {
            override fun findBySeriesIdOrderByEpisodeNo(seriesId: Long) = flow {
                delay(slowMs)
                if (fail) throw IllegalStateException("episode db down")
                emitAll(episodeRepository.findBySeriesIdOrderByEpisodeNo(seriesId))
                finished?.invoke()
            }
        }

    private fun histories(slowMs: Long = 300, fail: Boolean = false, finished: (() -> Unit)? = null) =
        object : WatchHistoryRepository by watchHistoryRepository {
            override fun findByUserIdAndSeriesId(userId: Long, seriesId: Long) = flow {
                delay(slowMs)
                if (fail) throw IllegalStateException("history db down")
                emitAll(watchHistoryRepository.findByUserIdAndSeriesId(userId, seriesId))
                finished?.invoke()
            }
        }

    @Test
    fun `회차 목록과 시청 기록을 동시에 조회한다`() = runTest {
        val service = SeriesDetailService(seriesRepository, episodes(), histories())

        val detail = service.getDetail(seriesId = 1, userId = 1)

        assertEquals(3, detail.episodes.size)
        assertEquals(2, detail.watchHistory.size)
        assertEquals(300, currentTime, "순차 조회였다면 600")
    }

    @Test
    fun `작품이 없으면 404`() = runTest {
        val service = SeriesDetailService(seriesRepository, episodes(), histories())

        val e = assertFailsWith<ResponseStatusException> { service.getDetail(seriesId = 999, userId = 1) }
        assertEquals(404, e.statusCode.value())
    }

    @Test
    fun `회차 목록이 실패하면 전체가 실패하고 시청 기록 조회는 취소된다`() = runTest {
        var historyFinished = false
        val service = SeriesDetailService(
            seriesRepository,
            episodes(slowMs = 100, fail = true),
            histories(slowMs = 300, finished = { historyFinished = true }),
        )

        assertFailsWith<IllegalStateException> { service.getDetail(seriesId = 1, userId = 1) }
        assertFalse(historyFinished, "형제 코루틴이 실패하면 남은 작업은 취소돼야 한다")
        assertEquals(100, currentTime, "실패 즉시 끝나야지, 시청 기록 300ms를 기다리면 안 된다")
    }

    @Test
    fun `시청 기록이 실패하면 빈 시청 기록으로 응답한다`() = runTest {
        var episodesFinished = false
        val service = SeriesDetailService(
            seriesRepository,
            episodes(slowMs = 300, finished = { episodesFinished = true }),
            histories(slowMs = 100, fail = true),
        )

        val detail = service.getDetail(seriesId = 1, userId = 1)

        assertTrue(episodesFinished)
        assertEquals(3, detail.episodes.size)
        assertEquals(emptyList(), detail.watchHistory)
    }
}
