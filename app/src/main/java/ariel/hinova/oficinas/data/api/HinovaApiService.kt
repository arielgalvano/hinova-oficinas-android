package ariel.hinova.oficinas.data.api

import ariel.hinova.oficinas.data.model.IndicacaoRequest
import ariel.hinova.oficinas.data.model.OficinasResponse
import ariel.hinova.oficinas.data.model.IndicacaoApiResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query


interface HinovaApiService {

    // GET /api/Oficina?codigoAssociacao=601&cpfAssociado=""
    @GET("Api/Oficina")
    suspend fun listarOficinas(
        @Query("codigoAssociacao") codigoAssociacao: Int = 601,
        @Query("cpfAssociado") cpfAssociado: String = ""
    ): OficinasResponse

    // POST /api/Indicacao
    @POST("Api/Indicacao")
    suspend fun enviarIndicacao(
        @Body body: IndicacaoRequest
    ): IndicacaoApiResponse
}

