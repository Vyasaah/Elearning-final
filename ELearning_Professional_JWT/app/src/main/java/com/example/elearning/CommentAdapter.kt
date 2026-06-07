package com.example.elearning

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class CommentModel(
    val name: String,
    val content: String,
    val time: String
)

class CommentAdapter(private val commentList: ArrayList<CommentModel>) :
    RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tv_row_name)
        val tvContent: TextView = itemView.findViewById(R.id.tv_row_content)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comment_row, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val currentItem = commentList[position]
        holder.tvName.text = currentItem.name
        holder.tvContent.text = currentItem.content
    }

    override fun getItemCount(): Int {
        return commentList.size
    }
}