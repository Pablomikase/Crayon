package com.pdaa.crayon.dashboard.paintings.reel

import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidViewBinding
import com.google.android.material.carousel.CarouselLayoutManager
import com.google.android.material.carousel.CarouselSnapHelper
import com.pdaa.crayon.databinding.PaintingsScreenBinding
import com.pdaa.crayon.ui.models.PaintingUI


@Composable
fun PaintingsReel(
    paintingList: List<PaintingUI>
) {
    AndroidViewBinding(
        PaintingsScreenBinding::inflate
    ) {
        val carrouselAdapter = ImageAdapter().apply {
            submitList(paintingList)
        }
        carouselRecyclerView.layoutManager = CarouselLayoutManager()
        carouselRecyclerView.adapter = carrouselAdapter
        val snapHelper = CarouselSnapHelper()
        snapHelper.attachToRecyclerView(carouselRecyclerView)
    }

}