package com.jpmigaku.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "study_card_translations",
    primaryKeys = ["cardId", "languageTag"],
    foreignKeys = [
        ForeignKey(
            entity = StudyCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("languageTag")]
)
data class StudyCardTranslationEntity(
    val cardId: String,
    val languageTag: String,
    val meaning: String
)
