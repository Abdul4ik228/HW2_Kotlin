package com.example.hw2_kotlin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.hw2_kotlin.databinding.ItemGalleryFooterBinding

class GalleryFooterAdapter(private val onRetry: () -> Unit) :
    RecyclerView.Adapter<GalleryFooterAdapter.FooterHolder>() {
    enum class Mode { HIDDEN, LOADING, ERROR }

    private var mode = Mode.HIDDEN

    // Нижняя строка появляется только во время догрузки или при ошибке страницы.
    fun show(newMode: Mode) {
        if (mode == newMode) return
        val wasHidden = mode == Mode.HIDDEN
        mode = newMode
        when {
            wasHidden -> notifyItemInserted(0)
            mode == Mode.HIDDEN -> notifyItemRemoved(0)
            else -> notifyItemChanged(0)
        }
    }

    override fun getItemCount(): Int = if (mode == Mode.HIDDEN) 0 else 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FooterHolder {
        val binding = ItemGalleryFooterBinding.inflate(
            LayoutInflater.from(parent.context), parent, false,
        )
        val params = binding.root.layoutParams as StaggeredGridLayoutManager.LayoutParams
        params.isFullSpan = true
        binding.pageRetry.setOnClickListener { onRetry() }
        return FooterHolder(binding)
    }

    override fun onBindViewHolder(holder: FooterHolder, position: Int) {
        holder.binding.pageProgress.isVisible = mode == Mode.LOADING
        holder.binding.pageError.isVisible = mode == Mode.ERROR
    }

    class FooterHolder(val binding: ItemGalleryFooterBinding) :
        RecyclerView.ViewHolder(binding.root)
}
