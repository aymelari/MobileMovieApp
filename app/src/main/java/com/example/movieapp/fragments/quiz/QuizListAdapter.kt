package com.example.movieapp.fragments.quiz

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.R
import com.example.movieapp.model.quizModel.QuizListModel

class QuizListAdapter(
    private var quizzes: List<QuizListModel>,
    private val onStart: (QuizListModel) -> Unit,
    private val onDelete: (QuizListModel) -> Unit,
    private val onRename: (QuizListModel, String) -> Unit
) : RecyclerView.Adapter<QuizListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quiz, parent, false)
        return ViewHolder(view)
    }
    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.textQuizName)
        val watchlistName: TextView = view.findViewById(R.id.textQuizWatchlist)
        val btnStart: Button = view.findViewById(R.id.btnStartQuiz)
        val btnDelete: ImageView = view.findViewById(R.id.btnDeleteQuiz)
        val btnEdit: ImageView = view.findViewById(R.id.btnEditQuiz)

        init {
            btnStart.setOnClickListener {
                onStart(quizzes[absoluteAdapterPosition])
            }
            btnDelete.setOnClickListener {
                onDelete(quizzes[absoluteAdapterPosition])
            }
            btnEdit.setOnClickListener {
                val position = absoluteAdapterPosition
                val quiz = quizzes[position]
                showRenameDialog(itemView.context) { newName ->
                    onRename(quiz, newName)
                }
            }
        }

        private fun showRenameDialog(context: Context, callback: (String) -> Unit) {
            val input = EditText(context)
            AlertDialog.Builder(context)
                .setTitle("Rename Quiz")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    callback(input.text.toString())
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val q = quizzes[position]
        holder.name.text = q.name
        holder.watchlistName.text = "Watchlist: ${q.watchlistName}"
    }

    override fun getItemCount() = quizzes.size

    fun updateData(newList: List<QuizListModel>) {
        quizzes = newList
        notifyDataSetChanged()
    }
}
