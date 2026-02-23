package com.sonicflow.domain.model

data class Album(
    val id: Long,
    val name: String,
    val artist: String,
    val albumArtUri: String?,
    val year: Int?,
    val trackCount: Int,
    val tracks: List<Track> = emptyList()
)