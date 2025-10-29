package com.example.projeto4bimestre3.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import kotlinx.coroutines.launch

//  ViewModel: faz a ponte entre a interface (Compose) e o banco (Room)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    //  Criação do banco de dados usando o Room
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "halloween.db"
    ).build()

    //  Inserir uma casa no banco
    fun addHouse(name: String, address: String, scare: Int) {
        viewModelScope.launch {
            val house = House(
                name = name,
                address = address,
                scare_level = scare,
                visited_at = System.currentTimeMillis()
            )
            db.houseDao().insert(house)
        }
    }

    //  Buscar todas as casas cadastradas
    fun getAllHouses(onResult: (List<House>) -> Unit) {
        viewModelScope.launch {
            val houses = db.houseDao().getAll()
            onResult(houses)
        }
    }

    //  Inserir um doce em uma casa específica
    fun addCandy(houseId: Int, type: String, qty: Int) {
        viewModelScope.launch {
            val candy = Candy(
                house_id = houseId,
                type = type,
                qty = qty
            )
            db.candyDao().insert(candy)
        }
    }

    //  Buscar todos os doces de uma casa
    fun getCandyByHouse(houseId: Int, onResult: (List<Candy>) -> Unit) {
        viewModelScope.launch {
            val candies = db.candyDao().getByHouse(houseId)
            onResult(candies)
        }
    }

    //  Calcular o total de doces por casa
    fun getTotalCandyByHouse(houseId: Int, onResult: (Int) -> Unit) {
        viewModelScope.launch {
            val candies = db.candyDao().getByHouse(houseId)
            val total = candies.sumOf { it.qty }
            onResult(total)
        }
    }

    // Retorna o ranking (nome da casa -> total de doces)
    fun getCandyRanking(onResult: (List<Pair<String, Int>>) -> Unit) {
        viewModelScope.launch {
            val rankingData = db.candyDao().getCandyRanking()
            val houses = db.houseDao().getAll()

            val result = rankingData.mapNotNull { r ->
                val houseName = houses.find { it.id == r.houseId }?.name
                houseName?.let { it to r.totalCandy }
            }

            onResult(result)
        }
    }



}
