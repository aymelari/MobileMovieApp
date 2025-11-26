package com.example.movieapp.fragments.WatchlistFragment

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.R
import com.example.movieapp.model.WatchlistEntity

class WatchlistAdapter(
    private var watchlists: List<WatchlistEntity>,
    private val onItemClick: (WatchlistEntity) -> Unit,
    private val onSetCurrent: (WatchlistEntity) -> Unit,
    private val onRename: (WatchlistEntity, String) -> Unit
) : RecyclerView.Adapter<WatchlistAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.textWatchlistName)
        val editName: EditText = view.findViewById(R.id.editWatchlistName)
        val btnEdit: Button = view.findViewById(R.id.btnEditName)
        val iconSetCurrent: ImageView = view.findViewById(R.id.iconSetCurrent)


        init {

            // CLICK ITEM → OPEN DETAILS
            view.setOnClickListener {
                val pos = absoluteAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onItemClick(watchlists[pos])
                }
            }

            // CLICK STAR → SET CURRENT WATCHLIST
            iconSetCurrent.setOnClickListener {
                val pos = absoluteAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onSetCurrent(watchlists[pos])
                }
            }

            // rename button (same as before)
            btnEdit.setOnClickListener { enterEditMode() }

            editName.setOnEditorActionListener { _, _, _ ->
                exitEditMode()
                true
            }
        }

        private fun enterEditMode() {
            txtName.visibility = View.GONE
            editName.visibility = View.VISIBLE
            editName.setText(txtName.text)
            editName.requestFocus()

            val imm = itemView.context.getSystemService(Context.INPUT_METHOD_SERVICE)
                    as InputMethodManager
            imm.showSoftInput(editName, InputMethodManager.SHOW_IMPLICIT)
        }

        private fun exitEditMode() {
            val newName = editName.text.toString().trim()
            val watchlist = watchlists[bindingAdapterPosition]

            if (newName.isNotEmpty() && newName != watchlist.name) {
                onRename(watchlist, newName)
            }

            txtName.visibility = View.VISIBLE
            editName.visibility = View.GONE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_watchlist, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val w = watchlists[position]
        holder.txtName.text = if (w.isCurrent) "⭐ ${w.name}" else w.name
    }

    override fun getItemCount() = watchlists.size

    fun updateData(newList: List<WatchlistEntity>) {
        watchlists = newList
        notifyDataSetChanged()
    }
}
