package cl.duoc.vitariosm.model

import com.google.gson.annotations.SerializedName

data class ConsejoResponse(
    @SerializedName("slip") val slip: ConsejoData
)

data class ConsejoData(
    @SerializedName("id") val id: Int,
    @SerializedName("advice") val consejo: String
)