package com.example.shortdrama

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.jupiter.api.Test
import java.util.concurrent.Executors
import kotlin.system.measureTimeMillis
import kotlin.test.assertTrue

// JPA(JDBC)를 코루틴에서 부르면 어떻게 되는지 재현한다.
// 스레드 하나짜리 디스패처 = Netty 이벤트 루프, Thread.sleep(200) = JDBC 쿼리라고 치자.
class BlockingCallTest {
    private fun blockingQuery() = Thread.sleep(200)

    private fun onEventLoop(block: suspend () -> Unit): Long =
        Executors.newSingleThreadExecutor().asCoroutineDispatcher().use { eventLoop ->
            runBlocking(eventLoop) { measureTimeMillis { block() } }
        }

    @Test
    fun `블로킹 호출을 그대로 부르면 launch를 해도 순차로 돈다`() {
        val took = onEventLoop {
            coroutineScope { repeat(2) { launch { blockingQuery() } } }
        }
        assertTrue(took >= 400, "이벤트 루프 스레드가 잡혀서 두 번째 쿼리가 기다린다: ${took}ms")
    }

    @Test
    fun `Dispatchers IO로 옮기면 이벤트 루프를 막지 않고 병렬로 돈다`() {
        val took = onEventLoop {
            coroutineScope { repeat(2) { launch { withContext(Dispatchers.IO) { blockingQuery() } } } }
        }
        assertTrue(took < 400, "IO 스레드 풀에서 동시에 돈다: ${took}ms")
    }
}
