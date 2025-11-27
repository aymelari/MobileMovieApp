# Main Features

## 1. Movie Search & Filtering
The application offers a movie search system that allows users to look up films by title, year, genre, director, or actor. All search results are retrieved in real time through the TMDB API using Retrofit, ensuring accurate and up-to-date information. Each movie in the results displays its poster, release year, and etc. to help users quickly identify the film they are interested in.Selecting a movie opens a detailed information page.

<div align="center">
  <img src="screenshots/ss1.png" width="350"/>
</div>

    
## 2. Watchlists
Users can create and manage multiple personalized watchlists within the app. Movies can be easily added to or removed from any watchlist, giving users full control over their collections. The entire watchlist system is powered by Room Database, which ensures that all watchlists and stored movies persist even after the app is closed. RecyclerView adapters handle dynamic updates, providing a smooth and responsive user experience when modifying lists.

<div align="center">
  <img src="screenshots/ss3.png" width="350"/>
</div>


## 3. Quiz Module
The quiz module allows users to generate quizzes based on the movies stored in their selected watchlist. The quiz system supports several types of questions, such as identifying the movie title, remembering the release year, or recalling key actors. The quiz interface tracks the user’s score and provides an interactive gameplay-like flow. It is fully integrated with Room, ViewModel, and LiveData, enabling quizzes to load data dynamically and update the UI without interruptions.

<div align="center">
  <img src="screenshots/ss4.png" width="350"/>
</div>

## 4. Movie Details
The movie details page provides an overview of a selected film. It presents a large poster at the top, followed by key information such as the movie title, director, release date, and main cast. A brief synopsis section is included to give users a sense of the story. The interface also offers interactive buttons that allow users to add the movie to their favorites or to a chosen watchlist. This screen is designed to be visually appealing and informative, giving users all essential details about a movie in a clear and structured way.

<div align="center">
  <img src="screenshots/ss2.png" width="350"/>
</div>

## 5. Recommended Movies
The application includes a personalized recommendations screen that displays movies suggested based on the user’s previously selected and rated films. Each recommendation is presented with a poster and title in a vertically scrollable list, allowing users to quickly browse through suggested content. This view provides an easy way for users to discover new movies aligned with their interests, enhancing the overall experience and engagement with the app.

<div align="center">
  <img src="screenshots/ss5.png" width="350"/>
</div>



