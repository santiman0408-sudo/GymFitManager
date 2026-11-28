package com.gymfitmanager.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.gymfitmanager.app.data.remote.firebase.FirebaseAuthManager
import com.gymfitmanager.app.data.worker.SedeSyncScheduler
import com.gymfitmanager.app.data.worker.SocioSyncScheduler
import com.gymfitmanager.app.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    private val authManager = FirebaseAuthManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarBarrasDelSistema()
        configurarEspacioToolbar()
        configurarNavegacion()
        configurarToolbar()
        configurarMenuLateral()

        // Programar sincronización de Sedes y Socios.
        programarSincronizacionInicial()
    }

    /**
     * Programa la sincronización inmediata y periódica
     * de Sedes y Socios.
     */
    private fun programarSincronizacionInicial() {

        // =============================================
        // SINCRONIZACIÓN DE SEDES
        // =============================================

        SedeSyncScheduler.programarSincronizacion(
            applicationContext
        )

        SedeSyncScheduler.programarSincronizacionPeriodica(
            applicationContext
        )

        // =============================================
        // SINCRONIZACIÓN DE SOCIOS
        // =============================================

        SocioSyncScheduler.programarSincronizacion(
            applicationContext
        )

        SocioSyncScheduler.programarSincronizacionPeriodica(
            applicationContext
        )
    }

    /**
     * Configura las barras del sistema.
     */
    private fun configurarBarrasDelSistema() {

        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        val controller = WindowInsetsControllerCompat(
            window,
            window.decorView
        )

        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
    }

    /**
     * Configura el espacio superior del Toolbar.
     */
    private fun configurarEspacioToolbar() {

        val toolbar = binding.toolbarPrincipal

        val alturaOriginal = toolbar.layoutParams.height
        val paddingIzquierdo = toolbar.paddingLeft
        val paddingSuperior = toolbar.paddingTop
        val paddingDerecho = toolbar.paddingRight
        val paddingInferior = toolbar.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(toolbar) { vista, insets ->

            val espacioSuperior = insets.getInsets(
                WindowInsetsCompat.Type.statusBars()
            ).top

            vista.setPadding(
                paddingIzquierdo,
                paddingSuperior + espacioSuperior,
                paddingDerecho,
                paddingInferior
            )

            val parametros = vista.layoutParams
            parametros.height = alturaOriginal + espacioSuperior
            vista.layoutParams = parametros

            insets
        }

        ViewCompat.requestApplyInsets(binding.drawerLayout)
    }

    /**
     * Configura el NavController y el NavHost.
     */
    private fun configurarNavegacion() {

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment

        navController = navHostFragment.navController

        navController.addOnDestinationChangedListener { _, _, _ ->

            binding.toolbarPrincipal.visibility = View.VISIBLE
            binding.toolbarPrincipal.title = "GymFitManager"

            if (binding.drawerLayout.isDrawerOpen(binding.navigationView)) {
                binding.drawerLayout.closeDrawer(binding.navigationView)
            }
        }
    }

    /**
     * Configura la barra superior.
     */
    private fun configurarToolbar() {

        supportActionBar?.hide()

        binding.toolbarPrincipal.apply {

            visibility = View.VISIBLE
            title = "GymFitManager"

            setTitleTextColor(Color.WHITE)

            setNavigationIcon(R.drawable.ic_menu)
            setNavigationIconTint(Color.WHITE)

            setNavigationOnClickListener {
                abrirOCerrarMenu()
            }
        }
    }

    /**
     * Configura el menú lateral.
     */
    private fun configurarMenuLateral() {

        binding.navigationView.setNavigationItemSelectedListener { item ->

            val destino = when (item.itemId) {

                R.id.nav_inicio -> R.id.nav_inicio

                R.id.nav_sedes -> R.id.nav_sedes

                R.id.nav_socios -> R.id.nav_socios

                else -> null
            }

            if (destino != null) {

                if (navController.currentDestination?.id != destino) {
                    navController.navigate(destino)
                }

                binding.navigationView.setCheckedItem(item.itemId)

            } else {

                when (item.itemId) {

                    R.id.nav_cerrar_sesion -> {
                        confirmarCerrarSesion()
                    }
                }
            }

            binding.drawerLayout.closeDrawer(binding.navigationView)

            true
        }
    }

    /**
     * Muestra una confirmación antes de cerrar sesión.
     */
    private fun confirmarCerrarSesion() {

        MaterialAlertDialogBuilder(this)
            .setTitle("Cerrar sesión")
            .setMessage(
                "¿Estás seguro de que deseas cerrar tu sesión en GymFitManager?"
            )
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Cerrar sesión") { _, _ ->
                cerrarSesion()
            }
            .show()
    }

    /**
     * Cierra Firebase Authentication y regresa al Login.
     */
    private fun cerrarSesion() {

        authManager.cerrarSesion()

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
     * Abre o cierra el menú lateral.
     */
    private fun abrirOCerrarMenu() {

        if (binding.drawerLayout.isDrawerOpen(binding.navigationView)) {

            binding.drawerLayout.closeDrawer(binding.navigationView)

        } else {

            binding.drawerLayout.openDrawer(binding.navigationView)
        }
    }
}
