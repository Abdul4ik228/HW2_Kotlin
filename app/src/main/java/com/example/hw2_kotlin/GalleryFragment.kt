package com.example.hw2_kotlin

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.hw2_kotlin.databinding.FragmentGalleryBinding
import kotlinx.coroutines.launch

class GalleryFragment : Fragment(R.layout.fragment_gallery) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentGalleryBinding.bind(view)
        val viewModel = ViewModelProvider(requireActivity())[GalleryViewModel::class.java]

        var detailOpening = false

        val photoAdapter = PhotoAdapter { url, number ->
            if (!detailOpening && !parentFragmentManager.isStateSaved) {
                detailOpening = true

                parentFragmentManager.beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(R.id.main, PhotoDetailFragment.newInstance(url, number))
                    .addToBackStack(null)
                    .commit()
            }
        }

        val footerAdapter = GalleryFooterAdapter(viewModel::retry)
        val grid = StaggeredGridLayoutManager(
            resources.getInteger(R.integer.gallery_columns),
            RecyclerView.VERTICAL,
        )
        binding.photoList.layoutManager = grid
        binding.photoList.adapter = ConcatAdapter(photoAdapter, footerAdapter)
        binding.retryButton.setOnClickListener { viewModel.retry() }

        // Последняя видимая позиция берётся из всех колонок сетки.
        binding.photoList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val lastVisible = grid.findLastVisibleItemPositions(null).maxOrNull() ?: return
                val photoCount = photoAdapter.itemCount
                if (photoCount > 0 && lastVisible >= photoCount - 1) {
                    // Обновляем список после того, как RecyclerView обработает прокрутку.
                    recyclerView.post {
                        if (recyclerView.isAttachedToWindow && photoAdapter.itemCount == photoCount) {
                            viewModel.loadNextPage()
                        }
                    }
                }
            }
        })

        // Пока экран виден, отображаем актуальное состояние из ViewModel.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    photoAdapter.showPhotos(state.photos)
                    val hasPhotos = state.photos.isNotEmpty()
                    binding.photoList.isVisible = hasPhotos
                    binding.initialProgress.isVisible = !hasPhotos && state.isLoading
                    binding.initialError.isVisible = !hasPhotos && state.hasError
                    footerAdapter.show(
                        when {
                            hasPhotos && state.isLoading -> GalleryFooterAdapter.Mode.LOADING
                            hasPhotos && state.hasError -> GalleryFooterAdapter.Mode.ERROR
                            else -> GalleryFooterAdapter.Mode.HIDDEN
                        },
                    )
                }
            }
        }
    }
}
