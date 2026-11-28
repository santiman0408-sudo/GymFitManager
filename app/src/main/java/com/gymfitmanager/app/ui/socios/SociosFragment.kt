package com.gymfitmanager.app.ui.socios

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.gymfitmanager.app.R
import com.gymfitmanager.app.data.local.entity.SocioEntity
import com.gymfitmanager.app.ui.sedes.SedeViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class SociosFragment : Fragment(R.layout.fragment_socios) {

    private val socioViewModel: SocioViewModel by viewModels()

    private val sedeViewModel: SedeViewModel by viewModels()

    private lateinit var socioAdapter: SocioAdapter

    private lateinit var autoCompleteSede: MaterialAutoCompleteTextView
    private lateinit var txtMensajeSedes: TextView
    private lateinit var txtTotalSocios: TextView
    private lateinit var txtEstadoVacioSocios: TextView
    private lateinit var recyclerSocios: RecyclerView
    private lateinit var edtBuscarSocio: TextInputEditText
    private lateinit var btnNuevoSocio: MaterialButton

    private var sedesDisponibles =
        emptyList<com.gymfitmanager.app.data.local.entity.SedeEntity>()

    private var sedeSeleccionadaId: String = ""

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        inicializarComponentes(view)
        configurarRecyclerView()
        configurarSelectorSede()
        configurarBuscador()
        configurarBotonNuevoSocio()
        observarSedes()
        observarSocios()
        observarErrores()
        observarMensajesOperacion()
    }

    // ---------------------------------------------------------
    // INICIALIZAR COMPONENTES
    // ---------------------------------------------------------

    private fun inicializarComponentes(view: View) {

        autoCompleteSede =
            view.findViewById(R.id.autoCompleteSede)

        txtMensajeSedes =
            view.findViewById(R.id.txtMensajeSedes)

        txtTotalSocios =
            view.findViewById(R.id.txtTotalSocios)

        txtEstadoVacioSocios =
            view.findViewById(R.id.txtEstadoVacioSocios)

        recyclerSocios =
            view.findViewById(R.id.recyclerSocios)

        edtBuscarSocio =
            view.findViewById(R.id.edtBuscarSocio)

        btnNuevoSocio =
            view.findViewById(R.id.btnNuevoSocio)
    }

    // ---------------------------------------------------------
    // CONFIGURAR RECYCLERVIEW
    // ---------------------------------------------------------

    private fun configurarRecyclerView() {

        socioAdapter = SocioAdapter(
            onEditarClick = { socioSeleccionado ->
                mostrarFormularioSocio(socioSeleccionado)
            },
            onEliminarClick = { socioSeleccionado ->
                confirmarEliminacionSocio(socioSeleccionado)
            }
        )

        recyclerSocios.adapter = socioAdapter
    }

    // ---------------------------------------------------------
    // CONFIRMAR ELIMINACIÓN DE SOCIO
    // ---------------------------------------------------------

    private fun confirmarEliminacionSocio(socio: SocioEntity) {

        val nombreCompleto =
            "${socio.nombres} ${socio.apellidos}".trim()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Eliminar socio")
            .setMessage(
                "¿Estás seguro de que deseas eliminar a " +
                        "$nombreCompleto?\n\n" +
                        "Esta acción registrará la eliminación y " +
                        "se sincronizará con Firestore."
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->

                socioViewModel.eliminarSocio(socio.id)
            }
            .show()
    }

    // ---------------------------------------------------------
    // SELECTOR DE SEDES
    // ---------------------------------------------------------

    private fun configurarSelectorSede() {

        autoCompleteSede.setOnItemClickListener {
                _, _, position, _ ->

            val sede = sedesDisponibles.getOrNull(position)

            sede?.let {
                seleccionarSede(it.id)
            }
        }
    }

    private fun observarSedes() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                sedeViewModel.sedesActivas.collect { listaSedes ->

                    sedesDisponibles = listaSedes

                    val nombresSedes = listaSedes.map {
                        it.nombre
                    }

                    val adaptador = ArrayAdapter(
                        requireContext(),
                        android.R.layout.simple_list_item_1,
                        nombresSedes
                    )

                    autoCompleteSede.setAdapter(adaptador)

                    if (listaSedes.isEmpty()) {

                        sedeSeleccionadaId = ""

                        autoCompleteSede.setText("", false)

                        socioViewModel.seleccionarSede("")

                        btnNuevoSocio.isEnabled = false

                        txtMensajeSedes.text =
                            "No hay sedes activas disponibles."

                        actualizarEstadoVacio(
                            "Primero debes registrar una sede activa."
                        )

                        return@collect
                    }

                    btnNuevoSocio.isEnabled = true

                    txtMensajeSedes.text =
                        "Selecciona una sede para consultar sus socios."

                    val sedeActual = listaSedes.find {
                        it.id == sedeSeleccionadaId
                    }

                    val sedeInicial = sedeActual ?: listaSedes.first()

                    autoCompleteSede.setText(
                        sedeInicial.nombre,
                        false
                    )

                    seleccionarSede(sedeInicial.id)
                }
            }
        }
    }

    private fun seleccionarSede(sedeId: String) {

        sedeSeleccionadaId = sedeId

        socioViewModel.seleccionarSede(sedeId)

        txtTotalSocios.text = "0"

        if (sedeId.isBlank()) {
            actualizarEstadoVacio(
                "Selecciona una sede para visualizar sus socios."
            )
        }
    }

    // ---------------------------------------------------------
    // BUSCADOR DE SOCIOS
    // ---------------------------------------------------------

    private fun configurarBuscador() {

        edtBuscarSocio.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                    // No se requiere ninguna acción.
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    socioViewModel.buscarSocios(
                        s?.toString()?.trim() ?: ""
                    )
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {
                    // No se requiere ninguna acción.
                }
            }
        )
    }

    // ---------------------------------------------------------
    // BOTÓN NUEVO SOCIO
    // ---------------------------------------------------------

    private fun configurarBotonNuevoSocio() {

        btnNuevoSocio.setOnClickListener {

            if (sedeSeleccionadaId.isBlank()) {

                Toast.makeText(
                    requireContext(),
                    "Selecciona una sede antes de registrar un socio.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            mostrarFormularioSocio()
        }
    }

    // ---------------------------------------------------------
    // OBSERVAR SOCIOS
    // ---------------------------------------------------------

    private fun observarSocios() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                launch {

                    socioViewModel.socios.collect { listaSocios ->

                        txtTotalSocios.text =
                            listaSocios.size.toString()
                    }
                }

                launch {

                    socioViewModel.sociosFiltrados.collect { listaSocios ->

                        socioAdapter.submitList(listaSocios)

                        if (sedeSeleccionadaId.isBlank()) {

                            actualizarEstadoVacio(
                                "Selecciona una sede para visualizar sus socios."
                            )

                        } else if (listaSocios.isEmpty()) {

                            val busqueda = socioViewModel.busqueda.value

                            val mensaje = if (busqueda.isBlank()) {
                                "No hay socios registrados en esta sede."
                            } else {
                                "No se encontraron socios con esa búsqueda."
                            }

                            actualizarEstadoVacio(mensaje)

                        } else {

                            txtEstadoVacioSocios.visibility = View.GONE
                            recyclerSocios.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }

    private fun actualizarEstadoVacio(mensaje: String) {

        txtEstadoVacioSocios.text = mensaje

        txtEstadoVacioSocios.visibility = View.VISIBLE

        recyclerSocios.visibility = View.GONE
    }

    // ---------------------------------------------------------
    // OBSERVAR ERRORES
    // ---------------------------------------------------------

    private fun observarErrores() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                socioViewModel.mensajeError.collect { mensaje ->

                    if (!mensaje.isNullOrBlank()) {

                        Toast.makeText(
                            requireContext(),
                            mensaje,
                            Toast.LENGTH_LONG
                        ).show()

                        socioViewModel.limpiarMensajeError()
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------
    // OBSERVAR MENSAJES DE OPERACIÓN
    // ---------------------------------------------------------

    private fun observarMensajesOperacion() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                socioViewModel.mensajeOperacion.collect { mensaje ->

                    if (!mensaje.isNullOrBlank()) {

                        Toast.makeText(
                            requireContext(),
                            mensaje,
                            Toast.LENGTH_LONG
                        ).show()

                        socioViewModel.limpiarMensajeOperacion()
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------
    // FORMULARIO REGISTRAR / EDITAR SOCIO
    // ---------------------------------------------------------

    private fun mostrarFormularioSocio(
        socioExistente: SocioEntity? = null
    ) {

        if (sedeSeleccionadaId.isBlank()) {
            return
        }

        val esEdicion = socioExistente != null

        val contenedor = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 8)
        }

        val scrollView = ScrollView(requireContext()).apply {
            addView(contenedor)
        }

        fun crearCampo(
            titulo: String,
            valorInicial: String = "",
            tipo: Int = android.text.InputType.TYPE_CLASS_TEXT
        ): TextInputEditText {

            val input = TextInputEditText(requireContext()).apply {
                setText(valorInicial)
                inputType = tipo
                maxLines = 1
            }

            val inputLayout = TextInputLayout(requireContext()).apply {
                hint = titulo
                boxBackgroundMode =
                    TextInputLayout.BOX_BACKGROUND_OUTLINE
                addView(input)
            }

            val parametros = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12
            }

            contenedor.addView(inputLayout, parametros)

            return input
        }

        val edtNombres = crearCampo(
            "Nombres",
            socioExistente?.nombres ?: ""
        )

        val edtApellidos = crearCampo(
            "Apellidos",
            socioExistente?.apellidos ?: ""
        )

        val edtDocumento = crearCampo(
            "Documento de identidad",
            socioExistente?.documento ?: "",
            android.text.InputType.TYPE_CLASS_TEXT
        )

        val edtTelefono = crearCampo(
            "Teléfono",
            socioExistente?.telefono ?: "",
            android.text.InputType.TYPE_CLASS_PHONE
        )

        val edtCorreo = crearCampo(
            "Correo electrónico",
            socioExistente?.correo ?: "",
            android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS or
                    android.text.InputType.TYPE_CLASS_TEXT
        )

        val edtFechaNacimiento = crearCampo(
            "Fecha de nacimiento",
            socioExistente?.fechaNacimiento ?: ""
        )

        val edtDireccion = crearCampo(
            "Dirección",
            socioExistente?.direccion ?: ""
        )

        val titulo = if (esEdicion) {
            "Editar socio"
        } else {
            "Registrar nuevo socio"
        }

        val textoBoton = if (esEdicion) {
            "Actualizar"
        } else {
            "Guardar"
        }

        val dialogo = MaterialAlertDialogBuilder(requireContext())
            .setTitle(titulo)
            .setView(scrollView)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton(textoBoton, null)
            .create()

        dialogo.setOnShowListener {

            dialogo.getButton(
                android.app.AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val nombres = edtNombres.text.toString().trim()
                val apellidos = edtApellidos.text.toString().trim()
                val documento = edtDocumento.text.toString().trim()
                val telefono = edtTelefono.text.toString().trim()
                val correo = edtCorreo.text.toString().trim()
                val fechaNacimiento =
                    edtFechaNacimiento.text.toString().trim()
                val direccion = edtDireccion.text.toString().trim()

                when {
                    nombres.isBlank() -> {
                        edtNombres.error = "Ingresa los nombres"
                        edtNombres.requestFocus()
                    }

                    apellidos.isBlank() -> {
                        edtApellidos.error = "Ingresa los apellidos"
                        edtApellidos.requestFocus()
                    }

                    documento.isBlank() -> {
                        edtDocumento.error =
                            "Ingresa el documento de identidad"
                        edtDocumento.requestFocus()
                    }

                    telefono.isBlank() -> {
                        edtTelefono.error = "Ingresa el teléfono"
                        edtTelefono.requestFocus()
                    }

                    else -> {

                        if (socioExistente == null) {

                            val nuevoSocio = SocioEntity(
                                sedeId = sedeSeleccionadaId,
                                nombres = nombres,
                                apellidos = apellidos,
                                documento = documento,
                                telefono = telefono,
                                correo = correo,
                                fechaNacimiento =
                                    fechaNacimiento.ifBlank { null },
                                direccion = direccion,
                                estado = "ACTIVO"
                            )

                            socioViewModel.registrarSocio(nuevoSocio)

                        } else {

                            val socioActualizado =
                                socioExistente.copy(
                                    nombres = nombres,
                                    apellidos = apellidos,
                                    documento = documento,
                                    telefono = telefono,
                                    correo = correo,
                                    fechaNacimiento =
                                        fechaNacimiento.ifBlank { null },
                                    direccion = direccion
                                )

                            socioViewModel.actualizarSocio(
                                socioActualizado
                            )
                        }

                        dialogo.dismiss()
                    }
                }
            }
        }

        dialogo.show()
    }
}
