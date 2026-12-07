package com.serhiy.warrantykeeper.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WarrantyDao {
    @Query("SELECT * FROM warranties")
    fun observeAll(): Flow<List<Warranty>>

    @Query("SELECT * FROM warranties")
    suspend fun getAll(): List<Warranty>

    @Insert
    suspend fun insert(item: Warranty): Long

    @Insert
    suspend fun insertAll(items: List<Warranty>): List<Long>

    @Update
    suspend fun update(item: Warranty)

    @Delete
    suspend fun delete(item: Warranty)
}
