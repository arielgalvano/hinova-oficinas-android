package ariel.hinova.oficinas.domain.repository

import ariel.hinova.oficinas.domain.model.Oficina

interface OficinasRepository {
    suspend fun listarOficinas(): Result<List<Oficina>>
}
