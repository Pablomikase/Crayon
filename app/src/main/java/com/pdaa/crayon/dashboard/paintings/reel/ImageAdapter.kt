package com.pdaa.crayon.dashboard.paintings.reel

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pdaa.crayon.databinding.CustomImageContainerBinding
import com.pdaa.crayon.ui.models.PaintingUI
import java.io.File


class ImageAdapter() : ListAdapter<PaintingUI, ImageAdapter.PaintingViewHolder>(DiffCallback) {
    class PaintingViewHolder(private var binding: CustomImageContainerBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(paintingUI: PaintingUI) {
            binding.carouselImageView.setImageBitmap(BitmapFactory.decodeFile(paintingUI.path))
            binding.executePendingBindings()
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<PaintingUI>() {
        override fun areItemsTheSame(oldItem: PaintingUI, newItem: PaintingUI): Boolean =
            oldItem === newItem

        override fun areContentsTheSame(oldItem: PaintingUI, newItem: PaintingUI): Boolean =
            oldItem == newItem
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaintingViewHolder {
        return PaintingViewHolder(
            CustomImageContainerBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: PaintingViewHolder, position: Int) {
        val currentPaint = getItem(position)
        holder.bind(currentPaint)
    }
}

