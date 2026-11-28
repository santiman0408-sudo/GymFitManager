package com.gymfitmanager.app.ui.sedes

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.gymfitmanager.app.R
import com.gymfitmanager.app.data.local.entity.SedeEntity

class SedeAdapter(
    private val onEditarClick: (SedeEntity) -> Unit,
    private val onEliminarClick: (SedeEntity) -> Unit
) : ListAdapter<SedeEntity, SedeAdapter.SedeViewHolder>(
    SedeDiffCallback()
) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SedeViewHolder {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sede, parent, false)

        return SedeViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: SedeViewHolder,
        position: Int
    ) {
        val sede = getItem(position)

        holder.vincular(
            sede,
            onEditarClick,
            onEliminarClick
        )
    }

    class SedeViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        private val txtNombre: TextView =
            itemView.findViewById(R.id.txtNombreSede)

        private val txtDireccion: TextView =
            itemView.findViewById(R.id.txtDireccionSede)

        private val txtTelefono: TextView =
            itemView.findViewById(R.id.txtTelefonoSede)

        private val txtEstado: TextView =
            itemView.findViewById(R.id.txtEstadoSede)

        private val btnEditar: MaterialButton =
            itemView.findViewById(R.id.btnEditarSede)

        private val btnEliminar: MaterialButton =
            itemView.findViewById(R.id.btnEliminarSede)

        fun vincular(
            sede: SedeEntity,
            onEditarClick: (SedeEntity) -> Unit,
            onEliminarClick: (SedeEntity) -> Unit
        ) {

            // Mostrar nombre.
            txtNombre.text = sede.nombre

            // Mostrar dirección.
            txtDireccion.text = sede.direccion

            // Mostrar teléfono.
            txtTelefono.text = if (sede.telefono.isBlank()) {
                "Teléfono no registrado"
            } else {
                "Teléfono: ${sede.telefono}"
            }

            // Mostrar estado.
            txtEstado.text = if (sede.activa) {
                "Activa"
            } else {
                "Inactiva"
            }

            if (sede.activa) {
                txtEstado.setBackgroundColor(
                    Color.parseColor("#E8F7EE")
                )
                txtEstado.setTextColor(
                    Color.parseColor("#16A36A")
                )
            } else {
                txtEstado.setBackgroundColor(
                    Color.parseColor("#FDECEC")
                )
                txtEstado.setTextColor(
                    Color.parseColor("#C0392B")
                )
            }

            // Acción UPDATE.
            btnEditar.setOnClickListener {
                onEditarClick(sede)
            }

            // Acción DELETE.
            btnEliminar.setOnClickListener {
                onEliminarClick(sede)
            }
        }
    }

    private class SedeDiffCallback :
        DiffUtil.ItemCallback<SedeEntity>() {

        override fun areItemsTheSame(
            oldItem: SedeEntity,
            newItem: SedeEntity
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: SedeEntity,
            newItem: SedeEntity
        ): Boolean {
            return oldItem == newItem
        }
    }
}
