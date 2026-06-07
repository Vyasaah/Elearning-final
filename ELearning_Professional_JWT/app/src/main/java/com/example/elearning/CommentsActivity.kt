package com.example.elearning

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.elearning.data.SessionManager
import com.google.android.material.button.MaterialButton

class CommentsActivity : AppCompatActivity() {

    private lateinit var commentAdapter: CommentAdapter
    private lateinit var commentList: ArrayList<CommentModel>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_comments)

        val rvComments = findViewById<RecyclerView>(R.id.rv_comments)
        val etInput = findViewById<EditText>(R.id.et_comment_input)
        val btnSend = findViewById<MaterialButton>(R.id.btn_send)
        val btnBack = findViewById<ImageView>(R.id.btnBackComments)

        commentList = arrayListOf(
            CommentModel("Sarah Santoso", "Wah materinya susah banget pak.", "10.00"),
            CommentModel("Budi Gaming", "Kapan istirahat ya?", "10.15"),
            CommentModel("Siti Nurhaliza", "Terima kasih infonya.", "10.30")
        )

        commentAdapter = CommentAdapter(commentList)
        rvComments.layoutManager = LinearLayoutManager(this)
        rvComments.adapter = commentAdapter

        btnSend.setOnClickListener {
            val isiKomentar = etInput.text.toString().trim()

            if (isiKomentar.isNotEmpty()) {
                val userName = SessionManager.getName(this@CommentsActivity)
                    .ifEmpty { "Saya" }

                val newComment = CommentModel(userName, isiKomentar, "Now")
                commentList.add(newComment)

                commentAdapter.notifyItemInserted(commentList.size - 1)

                rvComments.scrollToPosition(commentList.size - 1)

                etInput.text.clear()
            } else {
                Toast.makeText(this, "Tulis komentar dulu...", Toast.LENGTH_SHORT).show()
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}