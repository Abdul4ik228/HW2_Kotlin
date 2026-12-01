package com.example.hw2_kotlin

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import coil.load
import com.example.hw2_kotlin.databinding.FragmentPhotoDetailBinding

class PhotoDetailFragment : Fragment(R.layout.fragment_photo_detail) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentPhotoDetailBinding.bind(view)
        val args = requireArguments()

        binding.detailImage.load(requireNotNull(args.getString(ARG_URL)))
        binding.detailCaption.text = getString(
            R.string.photo_number,
            args.getInt(ARG_NUMBER),
        )
    }

    companion object {
        private const val ARG_URL = "photo_url"
        private const val ARG_NUMBER = "photo_number"

        fun newInstance(url: String, number: Int): PhotoDetailFragment {
            return PhotoDetailFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_URL, url)
                    putInt(ARG_NUMBER, number)
                }
            }
        }
    }
}