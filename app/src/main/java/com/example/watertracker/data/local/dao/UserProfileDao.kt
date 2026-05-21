package com.example.watertracker.data.local.dao

import androidx.room.*
import com.example.watertracker.data.local.entity.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {

    @Query("Select * from user_profile where id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(userProfile: UserProfile)

    @Query("Update user_profile set custom_goal_ml = :goalMl where id = 1")
    suspend fun updateCustomGoalMl(goalMl: Int?)

    @Query("Update user_profile set calculated_goal_ml = :goalMl where id = 1")
    suspend fun updatedCalculatedGoal(goalMl: Int)
}