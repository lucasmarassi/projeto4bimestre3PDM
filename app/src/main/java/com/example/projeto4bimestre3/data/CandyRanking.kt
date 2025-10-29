package com.example.projeto4bimestre3.data

import androidx.room.ColumnInfo

data class CandyRanking(
    @ColumnInfo(name = "house_id") val houseId: Int,
    @ColumnInfo(name = "total_candy") val totalCandy: Int
)
