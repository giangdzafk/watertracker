package com.example.watertracker.data.repository

import com.example.watertracker.data.local.dao.InsightArticleDao
import com.example.watertracker.data.local.entity.InsightArticle
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class InsightRepository @Inject constructor(
    private val insightArticleDao: InsightArticleDao
) {

    fun getArticlesByCategory(category: String): Flow<List<InsightArticle>> =
        insightArticleDao.getArticlesByCategory(category)

    fun getUnreadCount(category: String): Flow<Int> =
        insightArticleDao.getUnreadCount(category)

    suspend fun markAsRead(articleId: Int) {
        insightArticleDao.markAsRead(articleId)
    }

    suspend fun seedArticlesIfEmpty(articles: List<InsightArticle>) {
        insightArticleDao.insertAll(articles)
    }
}