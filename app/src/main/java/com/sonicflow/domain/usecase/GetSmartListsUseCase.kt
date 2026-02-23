package com.sonicflow.domain.usecase

import com.sonicflow.domain.model.SmartList
import com.sonicflow.domain.model.SmartListType
import com.sonicflow.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetSmartListsUseCase @Inject constructor(
    private val getTracksUseCase: GetTracksUseCase
) {
    operator fun invoke(): Flow<List<SmartList>> = flow {
        getTracksUseCase().collect { tracks ->
            val smartLists = listOf(
                SmartList(
                    id = 1L,
                    name = "Recently Added",
                    type = SmartListType.RECENTLY_ADDED,
                    icon = 1, // On utilise des IDs simples
                    trackCount = tracks.size,
                    tracks = tracks.take(50)
                ),
                SmartList(
                    id = 2L,
                    name = "Most Played",
                    type = SmartListType.MOST_PLAYED,
                    icon = 2,
                    trackCount = tracks.size,
                    tracks = tracks.take(50)
                ),
                SmartList(
                    id = 3L,
                    name = "Favorites",
                    type = SmartListType.FAVORITES,
                    icon = 3,
                    trackCount = tracks.size,
                    tracks = tracks.take(50)
                ),
                SmartList(
                    id = 4L,
                    name = "Recently Played",
                    type = SmartListType.RECENTLY_PLAYED,
                    icon = 4,
                    trackCount = tracks.size,
                    tracks = tracks.take(50)
                )
            )
            emit(smartLists)
        }
    }
}