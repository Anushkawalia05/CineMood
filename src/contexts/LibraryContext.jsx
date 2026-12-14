import { useEffect, useMemo, useState } from "react";
import { LibraryContext } from "./library";
import { getCollection, setCollectionItem } from "../services/cineMoodApi";
import { useAuth } from "../hooks/useAuth";

export function LibraryProvider({ children }) {
  const { user } = useAuth();
  const [library, setLibrary] = useState({ owner: null, favorites: [], watchlist: [] });
  const [notice, setNotice] = useState(null);
  const favoriteIds = useMemo(() => library.owner === user?.id ? library.favorites : [], [library,user?.id]);
  const watchlistIds = useMemo(() => library.owner === user?.id ? library.watchlist : [], [library,user?.id]);

  useEffect(() => {
    let active = true;
    if (user) Promise.all([getCollection("favorites"), getCollection("watchlist")]).then(([favorites,watchlist]) => { if(active)setLibrary({owner:user.id,favorites,watchlist}); }).catch((error) => setNotice({text:error.message}));
    return () => { active = false; };
  }, [user]);

  const value = useMemo(() => ({
    favoriteIds,
    watchlistIds,
    async toggleFavorite(movie) {
      if (!user) { setNotice({text:"Sign in to save movies to your account."}); return; }
      const previousIds = favoriteIds;
      const removing = previousIds.includes(movie.id);
      await setCollectionItem("favorites", movie.id, !removing);
      setLibrary((current) => ({...current,owner:user.id,favorites:removing?current.favorites.filter((id)=>id!==movie.id):[...current.favorites,movie.id]}));
      setNotice({ text: removing ? `Removed ${movie.title} from favorites` : `Saved ${movie.title} to favorites`, undo: async () => { await setCollectionItem("favorites", movie.id, previousIds.includes(movie.id)); setLibrary((current)=>({...current,owner:user.id,favorites:previousIds})); } });
    },
    async toggleWatchlist(movie) {
      if (!user) { setNotice({text:"Sign in to save movies to your account."}); return; }
      const previousIds = watchlistIds;
      const removing = previousIds.includes(movie.id);
      await setCollectionItem("watchlist", movie.id, !removing);
      setLibrary((current) => ({...current,owner:user.id,watchlist:removing?current.watchlist.filter((id)=>id!==movie.id):[...current.watchlist,movie.id]}));
      setNotice({ text: removing ? `Removed ${movie.title} from Watch later` : `Added ${movie.title} to Watch later`, undo: async () => { await setCollectionItem("watchlist", movie.id, previousIds.includes(movie.id)); setLibrary((current)=>({...current,owner:user.id,watchlist:previousIds})); } });
    }
  }), [favoriteIds, watchlistIds,user]);

  useEffect(() => {
    if (!notice) return undefined;
    const timer = window.setTimeout(() => setNotice(null), 5000);
    return () => window.clearTimeout(timer);
  }, [notice]);

  return <LibraryContext.Provider value={value}>{children}{notice && <div className="library-toast" role="status" aria-live="polite"><span>{notice.text}</span><button type="button" onClick={(event) => { event.preventDefault(); event.stopPropagation(); notice.undo(); setNotice(null); }}>Undo</button><button type="button" className="library-toast-close" aria-label="Dismiss notification" onClick={(event) => { event.stopPropagation(); setNotice(null); }}>×</button></div>}</LibraryContext.Provider>;
}
