package com.example.projeto4bimestre3.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.projeto4bimestre3.data.House

@Dao
interface HouseDao {

    @Insert
    suspend fun insert(house: House)

    @Query("SELECT * FROM house")
    suspend fun getAll(): List<House>
}
