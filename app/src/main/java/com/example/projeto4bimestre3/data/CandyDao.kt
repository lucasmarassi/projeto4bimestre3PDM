package com.example.projeto4bimestre3.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface CandyDao {

    @Insert
    suspend fun insert(candy: Candy)

    @Query("SELECT * FROM candy WHERE house_id = :houseId")
    suspend fun getByHouse(houseId: Int): List<Candy>

    @Query("""
        SELECT 
            house_id AS house_id,       -- precisa bater com o @ColumnInfo de CandyRanking
            SUM(qty) AS total_candy     -- idem aqui
        FROM candy
        GROUP BY house_id
        ORDER BY total_candy DESC
    """)
    suspend fun getCandyRanking(): List<CandyRanking>
}
