package com.example.movieapp.QuizFragment


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.R
import com.example.movieapp.model.QuizEntity

class QuizListAdapter(
    private var quizzes: List<QuizEntity>,
    private val onItemClick: (QuizEntity) -> Unit
) : RecyclerView.Adapter<QuizListAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val quizName: TextView = view.findViewById(R.id.textQuizName)

        init {
            view.setOnClickListener {
                val quiz = quizzes[bindingAdapterPosition]
                onItemClick(quiz)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quiz, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val quiz = quizzes[position]
        holder.quizName.text = quiz.name
    }

    override fun getItemCount(): Int = quizzes.size

    fun updateData(newList: List<QuizEntity>) {
        quizzes = newList
        notifyDataSetChanged()
    }
}
