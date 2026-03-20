package com.nticonseil.mybordeauxmetropolevlib

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET

data class VeloResponse(
    val records: List<VeloRecord>
)

data class VeloRecord(
    val recordid: String,
    val fields: VeloFields
)

data class VeloFields(
    val ident: Int? = null,
    val nom: String = "",
    val commune: String? = null,
    val nbvelos: Int = 0,
    val nbplaces: Int = 0,
    val nbelec: Int? = null,
    @SerializedName("etat")
    val etat: String = "",
    val mdate: String? = null,
    val geo_point_2d: List<Double>? = null
)

data class Station(
    val id: Int,
    val name: String,
    val city: String,
    val bikes: Int,
    val freeDocks: Int,
    val electricBikes: Int,
    val status: String,
    val updatedAt: String?,
    val latitude: Double?,
    val longitude: Double?
) {
    val isConnected: Boolean
        get() = status == "CONNECTEE"
}

fun VeloRecord.toStation(): Station {
    val latitude = fields.geo_point_2d?.getOrNull(0)
    val longitude = fields.geo_point_2d?.getOrNull(1)

    return Station(
        id = fields.ident ?: recordid.hashCode(),
        name = fields.nom,
        city = fields.commune.orEmpty(),
        bikes = fields.nbvelos,
        freeDocks = fields.nbplaces,
        electricBikes = fields.nbelec ?: 0,
        status = fields.etat,
        updatedAt = fields.mdate,
        latitude = latitude,
        longitude = longitude
    )
}

interface VeloApi {
    @GET("api/records/1.0/search/?dataset=ci_vcub_p&rows=200")
    suspend fun getStations(): VeloResponse
}
