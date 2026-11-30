package com.example.hw2_kotlin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GalleryState(
    val photos: List<Photo> = emptyList(),
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
)

class GalleryViewModel : ViewModel() {
    // Список и состояние хранятся в памяти при повороте экрана.
    private val _state = MutableStateFlow(GalleryState())
    val state = _state.asStateFlow()

    private var page = 1
    private var endReached = false

    init {
        loadNextPage()
    }

    fun loadNextPage() {
        if (!_state.value.hasError) loadPage()
    }

    fun retry() {
        loadPage()
    }

    private fun loadPage() {
        val current = _state.value
        if (current.isLoading || endReached) return

        _state.value = current.copy(isLoading = true, hasError = false)

        viewModelScope.launch {
            try {
                val newPhotos = PhotoApi.service.getPhotos(page, PAGE_SIZE)
                if (current.photos.isEmpty() && newPhotos.isEmpty()) {
                    _state.value = current.copy(hasError = true)
                    return@launch
                }

                // После успеха добавляем фото в конец и переходим к следующей странице.
                endReached = newPhotos.size < PAGE_SIZE
                page++
                _state.value = GalleryState(photos = current.photos + newPhotos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // При ошибке номер страницы не меняется, и её можно запросить снова.
                _state.value = current.copy(hasError = true)
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
