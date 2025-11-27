# Main Features

## 1. Movie Search & Filtering
The application offers a movie search system that allows users to look up films by title, year, genre, director, or actor. All search results are retrieved in real time through the TMDB API using Retrofit, ensuring accurate and up-to-date information. Each movie in the results displays its poster, release year, and etc. to help users quickly identify the film they are interested in.Selecting a movie opens a detailed information page.

<div align="center">
  <img src="screenshots/ss1.png" width="250"/>
</div>

    
## 2. Watchlists
Users can create and manage multiple personalized watchlists within the app. Movies can be easily added to or removed from any watchlist, giving users full control over their collections. The entire watchlist system is powered by Room Database, which ensures that all watchlists and stored movies persist even after the app is closed. RecyclerView adapters handle dynamic updates, providing a smooth and responsive user experience when modifying lists.

<div align="center">
  <img src="screenshots/ss3.png" width="250"/>
</div>


## 3. Quiz Module
The quiz module allows users to generate quizzes based on the movies stored in their selected watchlist. The quiz system supports several types of questions, such as identifying the movie title, remembering the release year, or recalling key actors. The quiz interface tracks the user’s score and provides an interactive gameplay-like flow. It is fully integrated with Room, ViewModel, and LiveData, enabling quizzes to load data dynamically and update the UI without interruptions.

<div align="center">
  <img src="screenshots/ss4.png" width="250"/>
</div>

## 4. Movie Details
The movie details page provides an overview of a selected film. It presents a large poster at the top, followed by key information such as the movie title, director, release date, and main cast. A brief synopsis section is included to give users a sense of the story. The interface also offers interactive buttons that allow users to add the movie to their favorites or to a chosen watchlist. This screen is designed to be visually appealing and informative, giving users all essential details about a movie in a clear and structured way.

<div align="center">
  <img src="screenshots/ss2.png" width="250"/>
</div>

## 5. Recommended Movies
The application includes a personalized recommendations screen that displays movies suggested based on the user’s previously selected and rated films. Each recommendation is presented with a poster and title in a vertically scrollable list, allowing users to quickly browse through suggested content. This view provides an easy way for users to discover new movies aligned with their interests, enhancing the overall experience and engagement with the app.

<div align="center">
  <img src="screenshots/ss5.png" width="250"/>
</div>

# Technical Architecture
MovieApp is built using a modular architecture based on the MVVM (Model - View - ViewModel) pattern, combined with a Repository layer. This structure ensures separation of concerns, improves maintainability, and makes the app easier to extend. The application integrates multiple data sources, including the TMDB API and the local Room Database, and exposes data to the UI using LiveData and ViewModels.

<div align="center">
  <img src="screenshots/ss6.png" width="350"/>
</div>

## 1. Architecture Layers
### UI Layer (Fragments + Adapters)

The UI layer contains all fragments and RecyclerView adapters responsible for displaying lists and detailed screens. Fragments observe data exposed from ViewModels and update the interface reactively. Navigation between screens is handled using the Navigation Component to ensure safe transitions and type-safe argument passing. This layer includes files such as SearchFragment, MovieDetailsFragment, WatchlistFragment, QuizDetailsFragment, and their corresponding adapters.

### ViewModel Layer

ViewModels act as a communication bridge between the UI and the data layers. They hold UI state, prevent data loss on rotation, and perform asynchronous operations using Kotlin coroutines. For example, SearchViewModel handles API queries, WatchlistViewModel manages local database operations, and QuizViewModel prepares quiz questions from stored movies. LiveData is used to notify UI components whenever data changes.

### Repository Layer

The Repository layer centralizes all data operations and abstracts whether the data comes from the network or from the local database. This approach prevents fragments from handling data logic directly. For instance, searching for movies calls the Retrofit API, while loading watchlists or quiz data uses Room. The repository decides which data source to use and provides a clean interface for ViewModels.

### Data Layer (Room Database + Retrofit API)
#### Room Database

The local storage is implemented using Room with the entities MovieEntity, WatchlistEntity, WatchlistMovieEntity, and QuizEntity. DAOs provide methods for inserting, querying, and deleting records. Room ensures persistent storage of watchlists, favorites, and quiz configurations, allowing the app to function offline.

#### Retrofit + TMDB API

Remote data is retrieved using Retrofit. API responses are mapped into model classes and then displayed in the UI or stored in Room when needed. Glide is used to handle image loading efficiently, preventing memory issues and ensuring fast rendering of posters.

## 2. Implementation Choices

- MVVM was chosen to keep logic out of Fragments and to create a scalable architecture where UI updates automatically when data changes.

- Room Database was selected to provide long-term persistence for watchlists, favorites, and quizzes. It avoids data loss and reduces API calls.

- Kotlin Coroutines were used for asynchronous API and database operations to maintain smooth UI responsiveness.

- Retrofit was chosen for its simplicity and reliability when interacting with REST APIs, especially TMDB.

- Navigation Component ensures safe argument passing and organizes the app’s multiple screens cleanly.

- Glide was implemented for image loading because it handles caching, memory optimization, and fast display of movie posters.

# Technical Problems
- Certain search filters, especially those involving actors, sometimes return incomplete results depending on the TMDB API response structure. Better error handling or fallback queries are needed.

- In the quiz module, after the final question, the quiz-finished screen sometimes displays the answer buttons instead of a proper final score or summary.

- The quiz generator may also produce repeated questions when the chosen watchlist contains only a small number of movies. Because the algorithm relies on random selection without excluding previous answers, duplicates can occur, especially in short quizzes.

# Each Member's Contribution

<div align="center">
  <img src="screenshots/ss7.png" width="450"/>
</div>

<div align="center">
  <img src="screenshots/ss8.png" width="450"/>
</div>

## Aysu
I contributed primarily to the creation and management of the watchlist system, database setup, and initial project structure. My work included implementing WatchlistFragment, WatchlistMoviesAdapter, WatchlistDao, and setting up entities such as WatchlistEntity and WatchlistMovieEntity. I also handled the Retrofit configuration, TMDB API models, manifest updates, and various UI layouts. One feature I am most proud of is the watchlist management functionality, which allows users to create lists, add and remove movies, and persist everything using Room. Ensuring smooth RecyclerView updates and correct database operations took careful design and testing. A significant challenge was debugging entity relationships and foreign keys, especially when items were not updating or displaying correctly. My partner helped by identifying mismatched IDs and validating queries, which made solving these issues faster. I was surprised by how strict Android is about performing database operations off the main thread and how easily the app can crash without proper coroutine usage. I estimate my contribution to be around 50%.

## Narmin
My main contributions to the project focused on implementing the quiz system, improving the search functionality, and building several UI components. I worked extensively on files such as QuizDetailsFragment, QuizPlayFragment, QuizViewModel, and their related layouts. I also updated the search logic in SearchViewModel and enhanced the movie detail page in MovieDetailsFragment to support recommendations and additional information. One feature I am particularly proud of is the complete quiz module. It retrieves movies from a selected watchlist and generates dynamic questions. Building this system from scratch required coordinating navigation, database access, randomization logic, and UI updates. One challenge I faced was managing Room database interactions, especially when quiz data did not update correctly. My partner helped clarify issues related to DAOs and database threading, which made debugging easier. The most surprising thing I learned about Android development was how essential architecture patterns like MVVM are for maintaining clean code. I estimate my contribution to be around 50% of the project.


<div align="center">
  <img src="screenshots/mobile_video.mp4" width="450"/>
</div>



