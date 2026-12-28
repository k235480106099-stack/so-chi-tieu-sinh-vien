package com.example.data.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.CatEntertainmentColor
import com.example.ui.theme.CatFamilyColor
import com.example.ui.theme.CatFoodColor
import com.example.ui.theme.CatHousingColor
import com.example.ui.theme.CatOtherColor
import com.example.ui.theme.CatPartTimeColor
import com.example.ui.theme.CatScholarshipColor
import com.example.ui.theme.CatStudyColor
import com.example.ui.theme.CatTransportColor

enum class Category(
    val key: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    val color: Color
) {
    // Expense categories
    FOOD("FOOD", R.string.cat_food, Icons.Outlined.Restaurant, CatFoodColor),
    TRANSPORT("TRANSPORT", R.string.cat_transport, Icons.Outlined.DirectionsBus, CatTransportColor),
    STUDY("STUDY", R.string.cat_study, Icons.Outlined.School, CatStudyColor),
    HOUSING("HOUSING", R.string.cat_housing, Icons.Outlined.HomeWork, CatHousingColor),
    ENTERTAINMENT("ENTERTAINMENT", R.string.cat_entertainment, Icons.Outlined.Movie, CatEntertainmentColor),

    // Income categories
    FAMILY_SUPPORT("FAMILY_SUPPORT", R.string.cat_family_support, Icons.Outlined.VolunteerActivism, CatFamilyColor),
    PART_TIME_JOB("PART_TIME_JOB", R.string.cat_part_time, Icons.Outlined.WorkOutline, CatPartTimeColor),
    SCHOLARSHIP("SCHOLARSHIP", R.string.cat_scholarship, Icons.Outlined.WorkspacePremium, CatScholarshipColor),

    // Shared category
    OTHER("OTHER", R.string.cat_other, Icons.Outlined.Category, CatOtherColor);

    companion object {
        val expenseCategories: List<Category> = listOf(
            FOOD,
            TRANSPORT,
            STUDY,
            HOUSING,
            ENTERTAINMENT,
            OTHER
        )

        val incomeCategories: List<Category> = listOf(
            FAMILY_SUPPORT,
            PART_TIME_JOB,
            SCHOLARSHIP,
            OTHER
        )

        fun forType(type: TransactionType): List<Category> =
            if (type == TransactionType.INCOME) incomeCategories else expenseCategories

        fun defaultForType(type: TransactionType): Category =
            if (type == TransactionType.INCOME) FAMILY_SUPPORT else FOOD

        fun fromKey(key: String): Category =
            entries.firstOrNull { it.key == key } ?: OTHER
    }
}
