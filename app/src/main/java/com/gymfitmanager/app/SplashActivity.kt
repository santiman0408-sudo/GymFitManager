package com.gymfitmanager.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gymfitmanager.app.data.remote.firebase.FirebaseAuthManager
import com.gymfitmanager.app.data.remote.firebase.FirestoreManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale

class SplashActivity : AppCompatActivity() {

    companion object {
        private const val TIEMPO_SPLASH = 5000L

        private val ROLES_PERMITIDOS = setOf(
            "ADMIN_GENERAL",
            "ADMIN_SEDE",
            "ENTRENADOR",
            "RECEPCIONISTA"
        )
    }

    private val handler = Handler(Looper.getMainLooper())

    private val authManager = FirebaseAuthManager()
    private val firestoreManager = FirestoreManager()

    private val abrirPantallaCorrespondiente = Runnable {
        verificarSesion()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mostrar la pantalla de bienvenida.
        setContentView(R.layout.activity_splash)

        // Esperar cinco segundos antes de validar la sesión.
        handler.postDelayed(
            abrirPantallaCorrespondiente,
            TIEMPO_SPLASH
        )
    }

    /**
     * Comprueba si existe una sesión de Firebase.
     */
    private fun verificarSesion() {

        val usuario = authManager.obtenerUsuarioActual()

        // Si no existe una sesión, abrir Login.
        if (usuario == null) {
            abrirLogin()
            return
        }

        // Consultar el perfil del usuario autenticado.
        lifecycleScope.launch {

            try {

                val perfil = firestoreManager.obtenerDocumento(
                    "usuarios",
                    usuario.uid
                )

                // Comprobar que el perfil exista.
                if (perfil == null) {

                    authManager.cerrarSesion()
                    abrirLogin()
                    return@launch
                }

                // Obtener los datos del perfil.
                val activo = perfil["activo"] as? Boolean

                val rol = (perfil["rol"] as? String)
                    ?.trim()
                    ?.uppercase(Locale.ROOT)

                // Comprobar que la cuenta esté activa.
                if (activo != true) {

                    authManager.cerrarSesion()
                    abrirLogin()
                    return@launch
                }

                // Comprobar que el rol esté autorizado.
                if (rol !in ROLES_PERMITIDOS) {

                    authManager.cerrarSesion()
                    abrirLogin()
                    return@launch
                }

                // Usuario autenticado y autorizado.
                abrirMainActivity()

            } catch (e: CancellationException) {

                // Respetar la cancelación de la corrutina.
                throw e

            } catch (e: Exception) {

                // No permitir acceso si falla la validación.
                authManager.cerrarSesion()

                Toast.makeText(
                    this@SplashActivity,
                    "No se pudo validar tu sesión. Inicia sesión nuevamente.",
                    Toast.LENGTH_LONG
                ).show()

                abrirLogin()
            }
        }
    }

    /**
     * Abre la pantalla de inicio de sesión.
     */
    private fun abrirLogin() {

        val intent = Intent(
            this,
            LoginActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    /**
     * Abre el panel principal.
     */
    private fun abrirMainActivity() {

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

    override fun onDestroy() {

        // Cancelar la navegación pendiente.
        handler.removeCallbacks(
            abrirPantallaCorrespondiente
        )

        super.onDestroy()
    }
}
