package com.example.dailyroutinetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 分類實體 - 用於動態 Chips */
@Entity(tableName = "categories")
data class Category(@PrimaryKey(autoGenerate = true) val id: Int = 0, val name: String)
