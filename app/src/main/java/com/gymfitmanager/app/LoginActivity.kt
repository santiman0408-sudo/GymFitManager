package com.gymfitmanager.app

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gymfitmanager.app.data.remote.firebase.FirebaseAuthManager
import com.gymfitmanager.app.data.remote.firebase.FirestoreManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale

class LoginActivity : AppCompatActivity() {

    // Administradores de Firebase.
    private val authManager = FirebaseAuthManager()
    private val firestoreManager = FirestoreManager()

    // Componentes visuales.
    private lateinit var tilCorreo: TextInputLayout
    private lateinit var tilContrasena: TextInputLayout

    private lateinit var etCorreo: TextInputEditText
    private lateinit var etContrasena: TextInputEditText

    private lateinit var btnIniciarSesion: MaterialButton
    private lateinit var btnRecuperarContrasena: MaterialButton

    private lateinit var txtErrorLogin: TextView
    private lateinit var progressLogin: ProgressBar

    // Roles que pueden acceder a la aplicación.
    private val rolesPermitidos = setOf(
        "ADMIN_GENERAL",
        "ADMIN_SEDE",
        "ENTRENADOR",
        "RECEPCIONISTA"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)

        inicializarComponentes()
        configurarEventos()
    }

    /**
     * Relaciona los componentes Kotlin con activity_login.xml.
     */
    private fun inicializarComponentes() {

        tilCorreo = findViewById(R.id.tilCorreo)
        tilContrasena = findViewById(R.id.tilContrasena)

        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)

        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        btnRecuperarContrasena =
            findViewById(R.id.btnRecuperarContrasena)

        txtErrorLogin = findViewById(R.id.txtErrorLogin)
        progressLogin = findViewById(R.id.progressLogin)
    }

    /**
     * Configura las acciones de los botones.
     */
    private fun configurarEventos() {

        btnIniciarSesion.setOnClickListener {
            iniciarSesion()
        }

        btnRecuperarContrasena.setOnClickListener {
            recuperarContrasena()
        }
    }

    /**
     * Valida los campos e inicia la autenticación.
     */
    private fun iniciarSesion() {

        limpiarErrores()

        val correo = etCorreo.text
            ?.toString()
            ?.trim()
            .orEmpty()

        val contrasena = etContrasena.text
            ?.toString()
            .orEmpty()

        if (!validarCampos(correo, contrasena)) {
            return
        }

        cambiarEstadoCarga(true)

        lifecycleScope.launch {

            var autenticacionCompletada = false

            try {

                // 1. Autenticar al usuario en Firebase.
                val usuario = authManager.iniciarSesion(
                    correo,
                    contrasena
                )

                autenticacionCompletada = true

                // 2. Consultar el perfil del usuario en Firestore.
                val perfil = firestoreManager.obtenerDocumento(
                    "usuarios",
                    usuario.uid
                )

                if (perfil == null) {

                    authManager.cerrarSesion()
                    autenticacionCompletada = false

                    mostrarError(
                        "No existe un perfil registrado para este usuario."
                    )

                    return@launch
                }

                // 3. Obtener los datos del perfil.
                val activo = perfil["activo"] as? Boolean

                val rol = (perfil["rol"] as? String)
                    ?.trim()
                    ?.uppercase(Locale.ROOT)

                // 4. Comprobar si el usuario está habilitado.
                if (activo != true) {

                    authManager.cerrarSesion()
                    autenticacionCompletada = false

                    mostrarError(
                        "Tu cuenta está desactivada. Contacta al administrador."
                    )

                    return@launch
                }

                // 5. Comprobar el rol autorizado.
                if (rol !in rolesPermitidos) {

                    authManager.cerrarSesion()
                    autenticacionCompletada = false

                    mostrarError(
                        "Tu cuenta no tiene un rol autorizado."
                    )

                    return@launch
                }

                // 6. Acceder a la aplicación.
                Toast.makeText(
                    this@LoginActivity,
                    "Bienvenido a GymFitManager",
                    Toast.LENGTH_SHORT
                ).show()

                abrirPantallaPrincipal()

                autenticacionCompletada = false

            } catch (e: CancellationException) {

                // Evita mantener una sesión sin validar si se cancela
                // la operación mientras se consulta el perfil.
                if (autenticacionCompletada) {
                    authManager.cerrarSesion()
                }

                throw e

            } catch (e: Exception) {

                // Si Firebase autenticó al usuario, pero ocurrió
                // un error al validar su perfil, cerramos la sesión.
                if (autenticacionCompletada) {
                    authManager.cerrarSesion()
                }

                manejarErrorAutenticacion(e)

            } finally {

                cambiarEstadoCarga(false)
            }
        }
    }

    /**
     * Comprueba los datos ingresados por el usuario.
     */
    private fun validarCampos(
        correo: String,
        contrasena: String
    ): Boolean {

        var valido = true

        if (correo.isBlank()) {

            tilCorreo.error = "Ingresa tu correo electrónico"
            valido = false

        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {

            tilCorreo.error = "Ingresa un correo electrónico válido"
            valido = false
        }

        if (contrasena.isBlank()) {

            tilContrasena.error = "Ingresa tu contraseña"
            valido = false
        }

        return valido
    }

    /**
     * Envía el correo para restablecer la contraseña.
     */
    private fun recuperarContrasena() {

        tilCorreo.error = null
        txtErrorLogin.visibility = View.GONE

        val correo = etCorreo.text
            ?.toString()
            ?.trim()
            .orEmpty()

        if (correo.isBlank()) {

            tilCorreo.error =
                "Ingresa tu correo para recuperar la contraseña"

            etCorreo.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {

            tilCorreo.error = "Ingresa un correo válido"
            return
        }

        cambiarEstadoCarga(true)

        lifecycleScope.launch {

            try {

                authManager.recuperarContrasena(correo)

                Toast.makeText(
                    this@LoginActivity,
                    "Se envió el correo de recuperación.",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                mostrarError(
                    "No se pudo enviar el correo de recuperación."
                )

            } finally {

                cambiarEstadoCarga(false)
            }
        }
    }

    /**
     * Presenta los errores de Firebase al usuario.
     */
    private fun manejarErrorAutenticacion(error: Exception) {

        when (error) {

            is FirebaseFirestoreException -> {

                if (error.code ==
                    FirebaseFirestoreException.Code.PERMISSION_DENIED
                ) {

                    mostrarError(
                        "No tienes permiso para consultar tu perfil en Firestore. " +
                                "Verifica las reglas de seguridad."
                    )

                } else {

                    mostrarError(
                        "No se pudo consultar el perfil del usuario."
                    )
                }
            }

            is FirebaseAuthException -> {

                mostrarError(
                    when (error.errorCode) {

                        "ERROR_INVALID_EMAIL" ->
                            "El correo electrónico no es válido."

                        "ERROR_INVALID_CREDENTIAL",
                        "ERROR_WRONG_PASSWORD",
                        "ERROR_USER_NOT_FOUND" ->
                            "Correo o contraseña incorrectos."

                        "ERROR_USER_DISABLED" ->
                            "Esta cuenta está deshabilitada."

                        "ERROR_TOO_MANY_REQUESTS" ->
                            "Demasiados intentos. Inténtalo más tarde."

                        else ->
                            "No se pudo iniciar sesión. Verifica tus credenciales."
                    }
                )
            }

            else -> {

                mostrarError(
                    "Ocurrió un problema de conexión. Inténtalo nuevamente."
                )
            }
        }
    }

    /**
     * Muestra un mensaje de error en pantalla.
     */
    private fun mostrarError(mensaje: String) {

        txtErrorLogin.text = mensaje
        txtErrorLogin.visibility = View.VISIBLE
    }

    /**
     * Limpia los mensajes de validación.
     */
    private fun limpiarErrores() {

        tilCorreo.error = null
        tilContrasena.error = null

        txtErrorLogin.text = ""
        txtErrorLogin.visibility = View.GONE
    }

    /**
     * Controla el indicador de carga y los botones.
     */
    private fun cambiarEstadoCarga(cargando: Boolean) {

        progressLogin.visibility =
            if (cargando) View.VISIBLE else View.GONE

        btnIniciarSesion.isEnabled = !cargando
        btnRecuperarContrasena.isEnabled = !cargando
    }

    /**
     * Abre MainActivity y elimina Login del historial.
     */
    private fun abrirPantallaPrincipal() {

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
