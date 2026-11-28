package com.gymfitmanager.app.ui.socios

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gymfitmanager.app.R
import com.gymfitmanager.app.data.local.entity.SocioEntity
import com.google.android.material.button.MaterialButton

class SocioAdapter(
    private val onEditarClick: (SocioEntity) -> Unit,
    private val onEliminarClick: (SocioEntity) -> Unit = {}
) : ListAdapter<SocioEntity, SocioAdapter.SocioViewHolder>(
    SocioDiffCallback()
) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SocioViewHolder {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_socio, parent, false)

        return SocioViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: SocioViewHolder,
        position: Int
    ) {
        val socio = getItem(position)
        holder.vincular(socio)
    }

    inner class SocioViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        private val txtInicialesSocio: TextView =
            itemView.findViewById(R.id.txtInicialesSocio)

        private val txtNombreSocio: TextView =
            itemView.findViewById(R.id.txtNombreSocio)

        private val txtDocumentoSocio: TextView =
            itemView.findViewById(R.id.txtDocumentoSocio)

        private val txtTelefonoSocio: TextView =
            itemView.findViewById(R.id.txtTelefonoSocio)

        private val txtEstadoSocio: TextView =
            itemView.findViewById(R.id.txtEstadoSocio)

        private val btnEditarSocio: MaterialButton =
            itemView.findViewById(R.id.btnEditarSocio)

        private val btnEliminarSocio: MaterialButton =
            itemView.findViewById(R.id.btnEliminarSocio)

        fun vincular(socio: SocioEntity) {

            // Mostrar nombre completo.
            val nombreCompleto = listOf(
                socio.nombres,
                socio.apellidos
            )
                .filter { it.isNotBlank() }
                .joinToString(" ")

            txtNombreSocio.text = nombreCompleto

            // Mostrar documento.
            txtDocumentoSocio.text =
                "Documento: ${socio.documento}"

            // Mostrar teléfono.
            txtTelefonoSocio.text =
                "Teléfono: ${socio.telefono}"

            // Calcular iniciales del socio.
            txtInicialesSocio.text =
                obtenerIniciales(socio)

            // Configurar el estado.
            configurarEstado(socio.estado)

            // Acción para editar el socio.
            btnEditarSocio.setOnClickListener {
                onEditarClick(socio)
            }

            // Acción para solicitar la eliminación.
            btnEliminarSocio.setOnClickListener {
                onEliminarClick(socio)
            }
        }

        private fun obtenerIniciales(
            socio: SocioEntity
        ): String {

            val palabras = listOf(
                socio.nombres,
                socio.apellidos
            )
                .flatMap {
                    it.trim().split(Regex("\\s+"))
                }
                .filter { it.isNotBlank() }

            return palabras
                .take(2)
                .mapNotNull { it.firstOrNull() }
                .joinToString("")
                .uppercase()
                .ifBlank { "GF" }
        }

        private fun configurarEstado(
            estado: String
        ) {

            val estadoNormalizado = estado.trim()
                .uppercase()

            txtEstadoSocio.text = estadoNormalizado

            if (estadoNormalizado == "ACTIVO") {

                txtEstadoSocio.setTextColor(
                    Color.parseColor("#16A36A")
                )

                txtEstadoSocio.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#E8F7EE")
                    )

            } else {

                txtEstadoSocio.setTextColor(
                    Color.parseColor("#B91C1C")
                )

                txtEstadoSocio.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#FEE2E2")
                    )
            }
        }
    }

    class SocioDiffCallback : DiffUtil.ItemCallback<SocioEntity>() {

        override fun areItemsTheSame(
            oldItem: SocioEntity,
            newItem: SocioEntity
        ): Boolean {

            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: SocioEntity,
            newItem: SocioEntity
        ): Boolean {

            return oldItem == newItem
        }
    }
}
