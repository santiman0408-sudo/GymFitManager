package com.gymfitmanager.app.data.remote.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreManager(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) {

    /**
     * Guarda o actualiza un documento en una colección.
     */
    suspend fun guardarDocumento(
        coleccion: String,
        documentoId: String,
        datos: Map<String, Any>
    ) {
        firestore.collection(coleccion)
            .document(documentoId)
            .set(datos, SetOptions.merge())
            .await()
    }

    /**
     * Recupera un documento por su identificador.
     */
    suspend fun obtenerDocumento(
        coleccion: String,
        documentoId: String
    ): Map<String, Any>? {
        val resultado = firestore.collection(coleccion)
            .document(documentoId)
            .get()
            .await()

        return if (resultado.exists()) {
            resultado.data
        } else {
            null
        }
    }

    /**
     * Recupera todos los documentos de una colección.
     */
    suspend fun obtenerColeccion(
        coleccion: String
    ): List<Map<String, Any>> {
        val resultado = firestore.collection(coleccion)
            .get()
            .await()

        return resultado.documents.mapNotNull { documento ->
            documento.data?.plus("id" to documento.id)
        }
    }

    /**
     * Elimina un documento de una colección.
     */
    suspend fun eliminarDocumento(
        coleccion: String,
        documentoId: String
    ) {
        firestore.collection(coleccion)
            .document(documentoId)
            .delete()
            .await()
    }
}
