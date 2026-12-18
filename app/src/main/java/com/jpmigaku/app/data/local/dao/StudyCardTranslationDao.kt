package com.jpmigaku.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jpmigaku.app.data.local.entity.StudyCardTranslationEntity

@Dao
interface StudyCardTranslationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(translations: List<StudyCardTranslationEntity>)

    @Query("DELETE FROM study_card_translations WHERE cardId = :cardId")
    suspend fun deleteForCard(cardId: String)

    @Query("SELECT * FROM study_card_translations WHERE cardId IN (:cardIds)")
    suspend fun getForCards(cardIds: List<String>): List<StudyCardTranslationEntity>
}
