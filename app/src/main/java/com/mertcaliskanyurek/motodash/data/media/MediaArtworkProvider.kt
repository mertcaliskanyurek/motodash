package com.mertcaliskanyurek.motodash.data.media

import android.graphics.Bitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaArtworkProvider @Inject constructor() {
    private val _artwork = MutableStateFlow<Bitmap?>(null)
    val artwork: StateFlow<Bitmap?> = _artwork.asStateFlow()

    fun updateArtwork(bitmap: Bitmap?) {
        _artwork.value = bitmap
    }
}
