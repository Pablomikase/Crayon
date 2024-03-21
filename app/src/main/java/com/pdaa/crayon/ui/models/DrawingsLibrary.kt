package com.pdaa.crayon.ui.models

import com.pdaa.crayon.R

class DrawingsLibrary {

    companion object{
        val cataloge = listOf<Drawing>(
            Drawing(name = "blancos", sourceId = R.drawable.ic_launcher_foreground),
            Drawing(name = "verdes", sourceId = R.drawable.ic_launcher_foreground2),
            Drawing(name = "purpuras", sourceId = R.drawable.ic_launcher_foreground3),
            Drawing(name = "rosas", sourceId = R.drawable.ic_launcher_foreground4),

        )
    }

}