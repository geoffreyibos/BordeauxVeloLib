package com.nticonseil.mybordeauxmetropolevlib

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class VeloRepository(
    private val api: VeloApi = Retrofit.Builder()
        .baseUrl("https://opendata.bordeaux-metropole.fr/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(VeloApi::class.java)
) {
    suspend fun fetchStations(): List<Station> {
        return api.getStations()
            .records
            .map(VeloRecord::toStation)
            .sortedBy(Station::name)
    }
}
