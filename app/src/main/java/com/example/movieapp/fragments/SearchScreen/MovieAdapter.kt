import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movieapp.R
import com.example.movieapp.model.Movie

class MovieAdapter(private var movies: List<Movie>,
                   private val onItemClick: (Movie) -> Unit,
                   private val onItemLongClick: (Movie) -> Unit) :
    RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    fun updateMovies(newMovies: List<Movie>) {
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
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]

        // 🖼️ Load poster
        Glide.with(holder.itemView)
            .load("https://image.tmdb.org/t/p/w500${movie.poster_path}")
            .into(holder.poster)

        // 🎬 Set other text fields
        holder.title.text = movie.title
        holder.releaseDate.text = "Release: ${movie.release_date ?: "-"}"

        // TMDB’s movie search doesn’t give director name directly
        // so we leave it blank or placeholder
        holder.director.text = "Director: ${movie.director ?: "-"}"

        holder.itemView.setOnClickListener {
            onItemClick(movie)
        }

        // ✅ Long click → add to watchlist
        holder.itemView.setOnLongClickListener {
            onItemLongClick(movie)
            true
        }
    }

    override fun getItemCount(): Int = movies.size
}