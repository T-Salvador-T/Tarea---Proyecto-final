package edu.udb.sv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class RequestAdapter(
    private var requests: MutableList<Request>,
    private val onItemClick: (Request) -> Unit,
    private val onDeleteClick: (Request) -> Unit // ← Nuevo parámetro para eliminar
) : RecyclerView.Adapter<RequestAdapter.RequestViewHolder>() {

    class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPetName: TextView = itemView.findViewById(R.id.tvPetName)
        val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        val tvUserEmail: TextView = itemView.findViewById(R.id.tvUserEmail)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val btnDeleteRequest: Button = itemView.findViewById(R.id.btnDeleteRequest)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_request, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val request = requests[position]

        holder.tvPetName.text = "Mascota: ${request.petName}"
        holder.tvUserName.text = "Solicitante: ${request.userName}"
        holder.tvUserEmail.text = "Email: ${request.userEmail}"

        // Formatear fecha
        val date = Date(request.createdAt)
        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        holder.tvDate.text = "Fecha: ${formatter.format(date)}"

        // Configurar estado con los backgrounds correctos
        holder.tvStatus.text = request.status.uppercase()
        when (request.status) {
            "pending" -> {
                holder.tvStatus.setBackgroundResource(R.drawable.status_pending_bg)
            }
            "approved" -> {
                holder.tvStatus.setBackgroundResource(R.drawable.status_approved_bg)
            }
            "rejected" -> {
                holder.tvStatus.setBackgroundResource(R.drawable.status_rejected_bg)
            }
        }

        // Click en el item completo
        holder.itemView.setOnClickListener {
            onItemClick(request)
        }

        // Click en el botón eliminar
        holder.btnDeleteRequest.setOnClickListener {
            onDeleteClick(request)
        }
    }

    override fun getItemCount(): Int = requests.size

    fun updateList(newRequests: MutableList<Request>) {
        requests = newRequests
        notifyDataSetChanged()
    }
}