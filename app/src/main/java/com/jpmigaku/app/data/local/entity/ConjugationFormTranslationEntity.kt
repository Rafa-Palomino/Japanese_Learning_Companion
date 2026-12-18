package com.jpmigaku.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "conjugation_form_translations",
    primaryKeys = ["formId", "languageTag"],
    foreignKeys = [
        ForeignKey(
            entity = ConjugationFormEntity::class,
            parentColumns = ["id"],
            childColumns = ["formId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("languageTag")]
)
data class ConjugationFormTranslationEntity(
    val formId: String,
    val languageTag: String,
    val displayName: String,
    val whenTo: String,
    val howTo: String
)
