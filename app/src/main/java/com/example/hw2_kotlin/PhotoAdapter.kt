package com.example.hw2_kotlin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.request.CachePolicy
import com.example.hw2_kotlin.databinding.ItemPhotoBinding
import kotlin.math.roundToInt

class PhotoAdapter(private val onPhotoClick: (Int) -> Unit) :
    RecyclerView.Adapter<PhotoAdapter.PhotoHolder>() {
    private var photos = emptyList<Photo>()

    init {
        // После поворота RecyclerView восстанавливает прокрутку, когда список снова заполнен.
        stateRestorationPolicy = StateRestorationPolicy.PREVENT_WHEN_EMPTY
    }

    fun showPhotos(newPhotos: List<Photo>) {
        val oldSize = photos.size
        photos = newPhotos
        if (photos.size > oldSize) {
            notifyItemRangeInserted(oldSize, photos.size - oldSize)
        }
    }

    override fun getItemCount(): Int = photos.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoHolder {
        val binding = ItemPhotoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PhotoHolder(binding)
    }

    override fun onBindViewHolder(holder: PhotoHolder, position: Int) {
        holder.bind(photos[position], position + 1)
    }

    inner class PhotoHolder(private val binding: ItemPhotoBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) onPhotoClick(position)
            }
        }

        fun bind(photo: Photo, number: Int) {
            val image = binding.photoImage
            binding.root.contentDescription = image.resources.getString(R.string.photo_number, number)

            // Высота карточки зависит от ширины колонки и пропорций исходного фото.
            val params = image.layoutParams as ConstraintLayout.LayoutParams
            params.dimensionRatio = "H,${photo.width}:${photo.height}"
            image.layoutParams = params

            // Запрашиваем уменьшенную копию фото и включаем стандартный кэш Coil.
            val width = image.resources.getDimensionPixelSize(R.dimen.gallery_image_request_width)
            val height = (width.toDouble() * photo.height / photo.width).roundToInt().coerceAtLeast(1)
            val url = "${PhotoApi.BASE_URL}id/${photo.id}/$width/$height"
            image.load(url) {
                memoryCachePolicy(CachePolicy.ENABLED)
                diskCachePolicy(CachePolicy.ENABLED)
            }
        }
    }
}
