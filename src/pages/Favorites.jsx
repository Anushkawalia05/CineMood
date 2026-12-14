import { useEffect,useState } from "react";
import { Link,useNavigate } from "react-router-dom";
import MovieGrid from "../components/MovieGrid";
import Icon from "../components/Icon";
import { useLibrary } from "../hooks/useLibrary";
import { useAuth } from "../hooks/useAuth";
import { getLibraryMovies } from "../services/cineMoodApi";
import "../styles/home.css";
import "../styles/movie.css";
function Favorites(){
 const navigate=useNavigate(),{user}=useAuth(),{favoriteIds,watchlistIds,toggleFavorite,toggleWatchlist}=useLibrary();
 const [collection,setCollection]=useState("favorites"),[shelf,setShelf]=useState(null),ownerKey=`${user?.id||"guest"}/${collection}`;
 useEffect(()=>{let active=true;if(user)getLibraryMovies(collection).then(movies=>{if(active)setShelf({key:ownerKey,movies});}).catch(error=>{if(active)setShelf({key:ownerKey,movies:[],error:error.message});});return()=>{active=false;};},[ownerKey,user,collection,favoriteIds,watchlistIds]);
 const shelfReady=shelf?.key===ownerKey,movies=shelfReady?shelf.movies:[],error=shelfReady?shelf.error:"";
 const title=collection==="favorites"?"Your favorites shelf is waiting":collection==="watchlist"?"Your watch-later list is empty":"Your watched list is empty";
 return <main className="favorites-page"><section className="discover-header"><p className="discover-tagline">Your collection</p><h1>Favorite <span>Movies</span> <Icon className="discover-title-icon" name="heart" size={27}/></h1><p>Your movie lists are connected to your account and saved in the CineMood database.</p></section><div className="collection-tabs" role="tablist" aria-label="Your movie collection"><button type="button" role="tab" aria-selected={collection==="favorites"} className={collection==="favorites"?"is-active":""} onClick={()=>setCollection("favorites")}>Favorites <span>{favoriteIds.length}</span></button><button type="button" role="tab" aria-selected={collection==="watchlist"} className={collection==="watchlist"?"is-active":""} onClick={()=>setCollection("watchlist")}>Watch later <span>{watchlistIds.length}</span></button><button type="button" role="tab" aria-selected={collection==="watched"} className={collection==="watched"?"is-active":""} onClick={()=>setCollection("watched")}>Watched</button></div>{error&&<p className="movie-review-empty" role="alert">{error}</p>}{movies.length?<MovieGrid movies={movies} onMovieClick={movie=>navigate(`/movie/${movie.id}${movie.tmdbId?`?tmdbId=${movie.tmdbId}`:""}`)} onFavorite={toggleFavorite} favorites={favoriteIds} onWatchlist={toggleWatchlist} watchlist={watchlistIds}/>:!error&&(user?<div className="no-movies"><h2><Icon className="empty-state-icon" name="film" size={26}/> {title}</h2><p>Save movies from Discover to build this shelf.</p><Link className="empty-state-action" to="/movies">Explore the movie catalog →</Link></div>:<div className="no-movies"><h2>Sign in to see your movie shelves</h2><Link className="empty-state-action" to="/login">Sign in →</Link></div>)}</main>;
}
export default Favorites;
