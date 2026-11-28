package com.gymfitmanager.app.ui.sedes

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.gymfitmanager.app.R
import com.gymfitmanager.app.data.local.entity.SedeEntity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class SedesFragment : Fragment(R.layout.fragment_sedes) {

    private val viewModel: SedeViewModel by viewModels()

    private lateinit var sedeAdapter: SedeAdapter

    private lateinit var txtTotalSedes: TextView
    private lateinit var txtEstadoVacio: TextView
    private lateinit var recyclerSedes: RecyclerView
    private lateinit var btnNuevaSede: MaterialButton

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        inicializarComponentes(view)
        configurarRecyclerView()
        configurarBotonNuevaSede()
        observarSedes()
    }

    private fun inicializarComponentes(view: View) {

        txtTotalSedes = view.findViewById(R.id.txtTotalSedes)
        txtEstadoVacio = view.findViewById(R.id.txtEstadoVacio)
        recyclerSedes = view.findViewById(R.id.recyclerSedes)
        btnNuevaSede = view.findViewById(R.id.btnNuevaSede)
    }

    // Configurar el listado y conectar Editar y Eliminar.
    private fun configurarRecyclerView() {

        sedeAdapter = SedeAdapter(
            onEditarClick = { sedeSeleccionada ->
                mostrarFormularioSede(sedeSeleccionada)
            },
            onEliminarClick = { sedeSeleccionada ->
                confirmarEliminacion(sedeSeleccionada)
            }
        )

        recyclerSedes.adapter = sedeAdapter
    }

    // Botón para registrar una nueva sede.
    private fun configurarBotonNuevaSede() {

        btnNuevaSede.setOnClickListener {
            mostrarFormularioSede()
        }
    }

    // Formulario reutilizable para registrar o actualizar.
    private fun mostrarFormularioSede(
        sedeExistente: SedeEntity? = null
    ) {

        val esEdicion = sedeExistente != null

        val vistaFormulario = layoutInflater.inflate(
            R.layout.dialog_registrar_sede,
            null
        )

        val tilNombre = vistaFormulario.findViewById<TextInputLayout>(
            R.id.tilNombreSede
        )

        val tilDireccion = vistaFormulario.findViewById<TextInputLayout>(
            R.id.tilDireccionSede
        )

        val tilTelefono = vistaFormulario.findViewById<TextInputLayout>(
            R.id.tilTelefonoSede
        )

        val tilCorreo = vistaFormulario.findViewById<TextInputLayout>(
            R.id.tilCorreoSede
        )

        val edtNombre = vistaFormulario.findViewById<TextInputEditText>(
            R.id.edtNombreSede
        )

        val edtDireccion = vistaFormulario.findViewById<TextInputEditText>(
            R.id.edtDireccionSede
        )

        val edtTelefono = vistaFormulario.findViewById<TextInputEditText>(
            R.id.edtTelefonoSede
        )

        val edtCorreo = vistaFormulario.findViewById<TextInputEditText>(
            R.id.edtCorreoSede
        )

        val switchActiva = vistaFormulario.findViewById<MaterialSwitch>(
            R.id.switchSedeActiva
        )

        // Si es edición, cargar los datos actuales.
        sedeExistente?.let { sede ->
            edtNombre.setText(sede.nombre)
            edtDireccion.setText(sede.direccion)
            edtTelefono.setText(sede.telefono)
            edtCorreo.setText(sede.correo)
            switchActiva.isChecked = sede.activa
        }

        // Configurar el título y el botón según la operación.
        val titulo = if (esEdicion) {
            "Editar sede"
        } else {
            "Registrar nueva sede"
        }

        val textoBoton = if (esEdicion) {
            "Actualizar"
        } else {
            "Guardar"
        }

        val dialogo = MaterialAlertDialogBuilder(requireContext())
            .setTitle(titulo)
            .setView(vistaFormulario)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton(textoBoton, null)
            .create()

        dialogo.setOnShowListener {

            dialogo.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    // Obtener los datos del formulario.
                    val nombre = edtNombre.text.toString().trim()
                    val direccion = edtDireccion.text.toString().trim()
                    val telefono = edtTelefono.text.toString().trim()
                    val correo = edtCorreo.text.toString().trim()

                    // Limpiar errores anteriores.
                    tilNombre.error = null
                    tilDireccion.error = null
                    tilTelefono.error = null
                    tilCorreo.error = null

                    // Validar nombre.
                    if (nombre.isBlank()) {
                        tilNombre.error = "Ingresa el nombre de la sede"
                        edtNombre.requestFocus()
                        return@setOnClickListener
                    }

                    // Validar dirección.
                    if (direccion.isBlank()) {
                        tilDireccion.error = "Ingresa la dirección"
                        edtDireccion.requestFocus()
                        return@setOnClickListener
                    }

                    // Validar teléfono.
                    if (
                        telefono.isNotBlank() &&
                        !telefono.matches(Regex("^[0-9+()\\- ]{7,15}$"))
                    ) {
                        tilTelefono.error = "Ingresa un teléfono válido"
                        edtTelefono.requestFocus()
                        return@setOnClickListener
                    }

                    // Validar correo.
                    if (
                        correo.isNotBlank() &&
                        !Patterns.EMAIL_ADDRESS.matcher(correo).matches()
                    ) {
                        tilCorreo.error = "Ingresa un correo válido"
                        edtCorreo.requestFocus()
                        return@setOnClickListener
                    }

                    if (sedeExistente == null) {

                        // CREATE: registrar una sede nueva.
                        val nuevaSede = SedeEntity(
                            nombre = nombre,
                            direccion = direccion,
                            telefono = telefono,
                            correo = correo,
                            activa = switchActiva.isChecked
                        )

                        viewModel.registrarSede(nuevaSede)

                        Toast.makeText(
                            requireContext(),
                            "Sede registrada correctamente",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {

                        // UPDATE: conservar el ID y modificar los datos.
                        val sedeActualizada = sedeExistente.copy(
                            nombre = nombre,
                            direccion = direccion,
                            telefono = telefono,
                            correo = correo,
                            activa = switchActiva.isChecked
                        )

                        viewModel.actualizarSede(sedeActualizada)

                        Toast.makeText(
                            requireContext(),
                            "Sede actualizada correctamente",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    dialogo.dismiss()
                }
        }

        dialogo.show()
    }

    // DELETE: solicitar confirmación antes de eliminar.
    private fun confirmarEliminacion(sede: SedeEntity) {

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Eliminar sede")
            .setMessage(
                "¿Estás seguro de que deseas eliminar la sede \"${sede.nombre}\"?\n\n" +
                        "Esta acción eliminará el registro de la base de datos local."
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->

                // Ejecutar la eliminación mediante el ViewModel.
                viewModel.eliminarSede(sede)

                Toast.makeText(
                    requireContext(),
                    "Solicitud de eliminación enviada",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    // Observar los cambios de Room.
    private fun observarSedes() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                viewModel.sedes.collect { listaSedes ->

                    // Actualizar el contador.
                    txtTotalSedes.text = listaSedes.size.toString()

                    // Actualizar el adaptador.
                    sedeAdapter.submitList(listaSedes)

                    // Mostrar u ocultar el estado vacío.
                    val haySedes = listaSedes.isNotEmpty()

                    txtEstadoVacio.visibility =
                        if (haySedes) View.GONE else View.VISIBLE

                    recyclerSedes.visibility =
                        if (haySedes) View.VISIBLE else View.GONE
                }
            }
        }
    }
}
