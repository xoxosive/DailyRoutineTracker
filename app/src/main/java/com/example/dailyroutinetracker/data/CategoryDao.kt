package com.example.dailyroutinetracker.data

import androidx.lifecycle.LiveData
import androidx.room.*

/** 分類 DAO */
@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories ORDER BY id ASC")
    fun getAllCategories(): LiveData<List<Category>>

    @Query("SELECT * FROM categories ORDER BY id ASC")
    suspend fun getAllCategoriesSync(): List<Category>

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(category: Category)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<Category>)

    @Delete suspend fun delete(category: Category)

    @Query("SELECT COUNT(*) FROM categories WHERE name = :name")
    suspend fun getCategoryCountByName(name: String): Int
}
