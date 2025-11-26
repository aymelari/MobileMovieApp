import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movieapp.R
import com.example.movieapp.model.Movie

class MovieAdapter(
    private var movies: List<Movie>,
    private val onItemClick: (Movie) -> Unit,
    private val onItemLongClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    companion object {
        private const val TAG = "MovieAdapter"
    }

    fun updateMovies(newMovies: List<Movie>) {
        Log.d(TAG, "updateMovies called. oldSize=${movies.size}, newSize=${newMovies.size}")
        movies = newMovies
        notifyDataSetChanged()
    }

    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val poster: ImageView = itemView.findViewById(R.id.imagePoster)
        val title: TextView = itemView.findViewById(R.id.textTitle)
        val director: TextView = itemView.findViewById(R.id.textDirector)
        val releaseDate: TextView = itemView.findViewById(R.id.textReleaseDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        Log.d(TAG, "onCreateViewHolder called")
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        Log.d(TAG, "onBindViewHolder position=$position, id=${movie.id}, title=${movie.title}")

        // 🖼️ Load poster
        val posterUrl = "https://image.tmdb.org/t/p/w500${movie.poster_path}"
        Log.d(TAG, "Loading poster URL: $posterUrl")
        Glide.with(holder.itemView)
            .load(posterUrl)
            .into(holder.poster)

        // 🎬 Set other text fields
        holder.title.text = movie.title ?: "-"
        holder.releaseDate.text = "Release: ${movie.release_date ?: "-"}"
        holder.director.text = "Director: ${movie.director ?: "-"}"

        holder.itemView.setOnClickListener {
            Log.d(TAG, "Item clicked at position=$position")
            onItemClick(movie)
        }

        holder.itemView.setOnLongClickListener {
            Log.d(TAG, "Item long-clicked at position=$position")
            onItemLongClick(movie)
            true
        }
    }

    override fun getItemCount(): Int {
        val size = movies.size
        Log.d(TAG, "getItemCount = $size")
        return size
    }
}
