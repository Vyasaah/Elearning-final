package com.example.elearning.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.model.MaterialModel
import com.example.elearning.ui.common.FileViewerActivity

class MaterialAdapter(
    private val materialList: List<MaterialModel>
) : RecyclerView.Adapter<MaterialAdapter.MaterialViewHolder>() {

    class MaterialViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvTitle: TextView =
            itemView.findViewById(R.id.tvTitle)

        val tvDescription: TextView =
            itemView.findViewById(R.id.tvDescription)

        val btnOpenFile: Button =
            itemView.findViewById(R.id.btnOpenFile)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MaterialViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_material,
                parent,
                false
            )

        return MaterialViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: MaterialViewHolder,
        position: Int
    ) {
        val material = materialList[position]

        holder.tvTitle.text = material.title
        holder.tvDescription.text = material.description

        holder.btnOpenFile.setOnClickListener {
            val rawFileUrl = material.file_url

            if (rawFileUrl.isNullOrEmpty()) {
                Toast.makeText(
                    holder.itemView.context,
                    "File tidak tersedia",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val finalFileUrl = RetrofitClient.buildFileUrl(rawFileUrl)

            val intent = Intent(
                holder.itemView.context,
                FileViewerActivity::class.java
            )

            intent.putExtra("fileUrl", finalFileUrl)

            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return materialList.size
    }
}