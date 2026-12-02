package com.example.shortdrama.series

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext
import org.springframework.test.web.reactive.server.WebTestClient

@SpringBootTest
class SeriesControllerTest(@Autowired context: ApplicationContext) {
    private val client = WebTestClient.bindToApplicationContext(context).build()

    @Test
    fun `회차 목록은 회차 번호 순서로 내려간다`() {
        client.get().uri("/series/1/episodes").exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.length()").isEqualTo(3)
            .jsonPath("$[*].episodeNo").isEqualTo(listOf(1, 2, 3))
    }

    @Test
    fun `없는 작품의 회차 목록은 404`() {
        client.get().uri("/series/999/episodes").exchange()
            .expectStatus().isNotFound
    }
}
