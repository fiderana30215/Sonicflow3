package com.sonicflow.domain.usecase

import com.sonicflow.domain.model.Album
import com.sonicflow.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetAlbumsUseCase @Inject constructor(
    private val getTracksUseCase: GetTracksUseCase
) {
    operator fun invoke(): Flow<List<Album>> = flow {
        getTracksUseCase().collect { tracks ->
            val albums = tracks.groupBy { it.album ?: "Unknown Album" }
                .map { (albumName, albumTracks) ->
                    Album(
                        id = albumTracks.first().id.hashCode().toLong(),
                        name = albumName,
                        artist = albumTracks.first().artist,
                        albumArtUri = albumTracks.first().albumArtUri,
                        year = null, // À extraire des métadonnées si disponible
                        trackCount = albumTracks.size,
                        tracks = albumTracks
                    )
                }.sortedBy { it.name }
            emit(albums)
        }
    }
}