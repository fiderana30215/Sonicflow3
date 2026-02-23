package com.sonicflow.domain.model

enum class SmartListType {
    RECENTLY_ADDED,
    MOST_PLAYED,
    FAVORITES,
    RECENTLY_PLAYED,
    TOP_RATED
}

data class SmartList(
    val id: Long,
    val name: String,
    val type: SmartListType,
    val icon: Int,
    val trackCount: Int,
    val tracks: List<Track> = emptyList()
)