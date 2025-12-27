package com.pdaa.crayon.database.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pdaa.crayon.domain.sync.entity.DrawingCategory

@Entity(
    tableName = "category",
    indices = [Index(value = ["categoryId"], unique = true)]
)
data class CategoryDB(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val categoryId: String,      // "animals", "shapes"
    val name: String,             // "Animales" (Spanish)
    val nameEn: String,           // "Animals" (English)
    val iconUrl: String           // Remote icon URL
)

// Extension: Convert CategoryDB -> DrawingCategory (domain model)
fun CategoryDB.asDomainModel(): DrawingCategory {
    return DrawingCategory(
        id = this.categoryId,
        name = this.name,
        nameEn = this.nameEn,
        iconUrl = this.iconUrl
    )
}

// Extension: Convert DrawingCategory -> CategoryDB
fun DrawingCategory.asDBModel(): CategoryDB {
    return CategoryDB(
        categoryId = this.id,
        name = this.name,
        nameEn = this.nameEn,
        iconUrl = this.iconUrl
    )
}
