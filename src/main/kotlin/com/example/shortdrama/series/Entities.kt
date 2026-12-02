package com.example.shortdrama.series

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

// R2DBC는 JPA와 달리 연관관계/지연로딩이 없다. 그래서 FK는 객체 참조가 아니라 id 값으로 들고 있는다.
@Table
data class Series(
    @Id val id: Long? = null,
    val title: String,
    val description: String?,
)

@Table
data class Episode(
    @Id val id: Long? = null,
    val seriesId: Long,
    val episodeNo: Int,
    val title: String,
    val durationSec: Int,
)

@Table
data class WatchHistory(
    @Id val id: Long? = null,
    val userId: Long,
    val seriesId: Long,
    val episodeId: Long,
    val positionSec: Int,
    val updatedAt: LocalDateTime,
)
