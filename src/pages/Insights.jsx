import { useEffect, useMemo, useState } from "react";
import fallbackMovies from "../data/fallbackMovies";
import { useLibrary } from "../hooks/useLibrary";
import { getWatched } from "../services/cineMoodApi";
import "../styles/insights.css";

function Insights() {
  const { favoriteIds, watchlistIds } = useLibrary();
  const [watchedIds, setWatchedIds] = useState([]);
  useEffect(() => { getWatched().then(setWatchedIds); }, []);
  const watchedMovies = useMemo(() => fallbackMovies.filter((movie) => watchedIds.map(Number).includes(movie.id)), [watchedIds]);
  const savedMinutes = watchedMovies.reduce((total, movie) => total + (Number(movie.runtime) || 0), 0);
  const topGenre = useMemo(() => {
    const totals = watchedMovies.flatMap((movie) => movie.genre).reduce((map, genre) => map.set(genre, (map.get(genre) || 0) + 1), new Map());
    return [...totals].sort((a,b) => b[1]-a[1] || a[0].localeCompare(b[0]))[0]?.[0] || "—";
  }, [watchedMovies]);
  return <main className="insights-page">
    <header><p className="discover-tagline">Your CineMood profile</p><h1>Your viewing <span>insights</span></h1><p>A small snapshot of the movies you save and mark as watched.</p></header>
    <section className="insights-grid" aria-label="Personal movie statistics">
      <article><span>Watched</span><strong>{watchedMovies.length}</strong><small>movies in your history</small></article>
      <article><span>Favorites</span><strong>{favoriteIds.length}</strong><small>movies saved as favorites</small></article>
      <article><span>Watch later</span><strong>{watchlistIds.length}</strong><small>movies on your list</small></article>
      <article><span>Top genre</span><strong>{topGenre}</strong><small>from your watched movies</small></article>
    </section>
    <section className="insights-summary"><h2>Your movie time</h2><p>{Math.floor(savedMinutes/60)} hours {savedMinutes%60} minutes of runtime across your watched list.</p><small>These insights use the current CineMood sample catalogue and your demo library.</small></section>
  </main>;
}
export default Insights;
