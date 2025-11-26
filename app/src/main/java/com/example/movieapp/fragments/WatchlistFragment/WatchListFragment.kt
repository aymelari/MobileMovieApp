package com.example.movieapp.fragments.WatchlistFragment

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.MovieApp
import com.example.movieapp.R
import com.example.movieapp.model.WatchlistEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WatchListFragment : Fragment(R.layout.fragment_watchlist) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WatchlistAdapter
    private lateinit var btnAdd: Button
    private lateinit var btnFavorites: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewWatchlists)
        btnAdd = view.findViewById(R.id.btnAddWatchlist)
        btnFavorites = view.findViewById(R.id.btnFavorites)

        // NAVIGATE TO FAVORITES SCREEN
        btnFavorites.setOnClickListener {
            findNavController().navigate(R.id.favoritesFragment)
        }

        // SETUP ADAPTER FOR WATCHLISTS
        adapter = WatchlistAdapter(
            watchlists = emptyList(),

            onItemClick = { selected ->
                val bundle = Bundle().apply { putInt("watchlistId", selected.id) }
                findNavController().navigate(R.id.watchlistDetailsFragment, bundle)
            },

            onSetCurrent = { selected ->
                CoroutineScope(Dispatchers.IO).launch {
                    val dao = MovieApp.database.watchlistDao()
                    dao.clearCurrent()
                    dao.setCurrent(selected.id)
                    loadWatchlists()
                }
            },

            onRename = { watchlist, newName ->
                CoroutineScope(Dispatchers.IO).launch {
                    watchlist.name = newName
                    MovieApp.database.watchlistDao().updateWatchlist(watchlist)
                    loadWatchlists()
                }
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // ADD NEW WATCHLIST
        btnAdd.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                val dao = MovieApp.database.watchlistDao()
                val count = dao.getAllWatchlists().size + 1

                val newWatchlist = WatchlistEntity(
                    name = "Watchlist #$count",
                    isCurrent = false
                )

                dao.insertWatchlist(newWatchlist)
                loadWatchlists()
            }
        }

        // Load list initially
        loadWatchlists()
    }

    private fun loadWatchlists() {
        CoroutineScope(Dispatchers.IO).launch {
            val all = MovieApp.database.watchlistDao().getAllWatchlists()
            withContext(Dispatchers.Main) {
                adapter.updateData(all)
            }
        }
    }
}
