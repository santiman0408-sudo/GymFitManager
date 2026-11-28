package com.gymfitmanager.app.data.remote.firebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException

class FirestoreListTest {

    private val firestoreManager = FirestoreManager()
    private val firebaseAuth = FirebaseAuth.getInstance()

    companion object {
        private const val TAG = "FIRESTORE_LIST"
    }

    suspend fun verificarListaSedes() {

        Log.i(TAG, "========== INICIO PRUEBA LIST ==========")

        val usuarioActual = firebaseAuth.currentUser

        if (usuarioActual == null) {
            Log.e(TAG, "ERROR: No existe una sesión autenticada.")
            return
        }

        Log.i(TAG, "Usuario autenticado correctamente.")
        Log.i(TAG, "UID: ${usuarioActual.uid}")
        Log.i(TAG, "Correo: ${usuarioActual.email}")

        try {

            Log.i(TAG, "Consultando colección sedes...")

            val sedes = firestoreManager.obtenerColeccion("sedes")

            Log.i(TAG, "CONSULTA LIST AUTORIZADA")
            Log.i(TAG, "Cantidad de sedes: ${sedes.size}")

            if (sedes.isEmpty()) {
                Log.i(
                    TAG,
                    "La colección sedes está vacía."
                )
            } else {
                sedes.forEachIndexed { indice, sede ->

                    Log.i(
                        TAG,
                        "Sede ${indice + 1}: ${sede["id"]}"
                    )

                    Log.i(
                        TAG,
                        "Nombre: ${sede["nombre"]}"
                    )

                    Log.i(
                        TAG,
                        "Dirección: ${sede["direccion"]}"
                    )
                }
            }

        } catch (e: FirebaseFirestoreException) {

            Log.e(
                TAG,
                "ERROR DE FIRESTORE: ${e.code}",
                e
            )

            Log.e(
                TAG,
                "Detalle: ${e.message}"
            )

        } catch (e: Exception) {

            Log.e(
                TAG,
                "ERROR INESPERADO AL CONSULTAR SEDES",
                e
            )

        } finally {
            Log.i(TAG, "========== FIN PRUEBA LIST ==========")
        }
    }
}
