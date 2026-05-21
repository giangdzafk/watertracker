package com.example.watertracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.watertracker.data.local.entity.InsightArticle
import kotlinx.coroutines.flow.Flow

@Dao
interface InsightArticleDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)  // IGNORE: không ghi đè bài đã có
    suspend fun insertAll(articles: List<InsightArticle>)

    // Grid 2 cột theo tab category
    @Query("""
        SELECT * FROM insight_article 
        WHERE category = :category 
        ORDER BY created_at DESC
    """)
    fun getArticlesByCategory(category: String): Flow<List<InsightArticle>>

    @Query("UPDATE insight_article SET is_read = 1 WHERE id = :articleId")
    suspend fun markAsRead(articleId: Int)

    // Badge "New" — đếm bài chưa đọc theo category
    @Query("""
        SELECT COUNT(*) FROM insight_article 
        WHERE category = :category AND is_read = 0
    """)
    fun getUnreadCount(category: String): Flow<Int>
}