package com.gymfitmanager.app.data.remote.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class FirebaseAuthManager(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    companion object {
        private const val NOMBRE_APP_REGISTRO =
            "GymFitManagerUserRegistration"
    }

    /**
     * Devuelve el usuario que tiene una sesión activa.
     */
    fun obtenerUsuarioActual(): FirebaseUser? {
        return firebaseAuth.currentUser
    }

    /**
     * Indica si existe una sesión iniciada.
     */
    fun haySesionActiva(): Boolean {
        return firebaseAuth.currentUser != null
    }

    /**
     * Obtiene una instancia secundaria de Firebase Authentication.
     * Esta instancia permite registrar cuentas sin reemplazar
     * la sesión principal del administrador.
     */
    private fun obtenerAuthSecundario(context: Context): FirebaseAuth {
        val contextoAplicacion = context.applicationContext

        val aplicacionSecundaria =
            FirebaseApp.getApps(contextoAplicacion)
                .firstOrNull { it.name == NOMBRE_APP_REGISTRO }
                ?: FirebaseApp.initializeApp(
                    contextoAplicacion,
                    FirebaseApp.getInstance().options,
                    NOMBRE_APP_REGISTRO
                )
                ?: throw IllegalStateException(
                    "No se pudo inicializar Firebase para el registro."
                )

        return FirebaseAuth.getInstance(aplicacionSecundaria)
    }

    /**
     * Registra un usuario utilizando una instancia secundaria.
     *
     * La sesión principal del administrador no se modifica.
     */
    suspend fun registrarUsuario(
        context: Context,
        correo: String,
        contrasena: String
    ): FirebaseUser {

        val correoValidado = correo.trim()

        require(correoValidado.isNotBlank()) {
            "El correo electrónico es obligatorio."
        }

        require(contrasena.isNotBlank()) {
            "La contraseña es obligatoria."
        }

        val authSecundario = obtenerAuthSecundario(context)

        return try {
            val resultado = authSecundario
                .createUserWithEmailAndPassword(
                    correoValidado,
                    contrasena
                )
                .await()

            resultado.user
                ?: throw IllegalStateException(
                    "No se pudo obtener el usuario registrado."
                )
        } finally {
            // Cierra únicamente la sesión secundaria.
            // La sesión principal permanece activa.
            authSecundario.signOut()
        }
    }

    /**
     * Inicia sesión mediante correo y contraseña.
     * Utiliza la instancia principal de Firebase Authentication.
     */
    suspend fun iniciarSesion(
        correo: String,
        contrasena: String
    ): FirebaseUser {

        val resultado = firebaseAuth
            .signInWithEmailAndPassword(
                correo.trim(),
                contrasena
            )
            .await()

        return resultado.user
            ?: throw IllegalStateException(
                "No se pudo obtener el usuario autenticado."
            )
    }

    /**
     * Envía un correo para restablecer la contraseña.
     */
    suspend fun recuperarContrasena(correo: String) {
        firebaseAuth
            .sendPasswordResetEmail(correo.trim())
            .await()
    }

    /**
     * Cierra la sesión del usuario principal.
     */
    fun cerrarSesion() {
        firebaseAuth.signOut()
    }
}
