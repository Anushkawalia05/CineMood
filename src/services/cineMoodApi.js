const API = import.meta.env.VITE_CINEMOOD_API || "http://localhost:8080/api";
export const sessionToken = () => localStorage.getItem("cinemood:session-token");
export async function request(path, options = {}) {
  const headers = new Headers(options.headers || {});
  if (options.body && !(options.body instanceof FormData)) headers.set("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
  if (sessionToken()) headers.set("Authorization", `Bearer ${sessionToken()}`);
  let response;
  try { response = await fetch(`${API}${path}`, { ...options, headers }); }
  catch { throw new Error("CineMood cannot reach its local service. Start the backend and try again."); }
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.error || data.message || "CineMood could not complete this request.");
  return data;
}
export const form = (values) => new URLSearchParams(Object.entries(values).map(([k,v])=>[k,String(v)]));
export async function getReviews(movieId) { return request(`/reviews?movieId=${encodeURIComponent(movieId)}`); }
export async function addReview(movieId, score, text, spoiler = false) { await request("/reviews", { method:"POST", body:form({movieId,score,text,spoiler}) }); return { name:"You", score:Number(score), text:text.trim(), date:new Date().toISOString().slice(0,10), own:true }; }
export async function voteReview(reviewId) { return request(`/reviews/${reviewId}/helpful`,{method:"POST"}); }
export async function reportReview(reviewId,reason) { return request(`/reviews/${reviewId}/report`,{method:"POST",body:form({reason})}); }
export async function getCollection(name) { return request(`/${name}`); }
export async function getLibraryMovies(name) { const table=name==="watched"?"watch_history":name;return request(`/library/${table}`); }
export async function setCollectionItem(name,movieId,saved) { return request(`/${name}?movieId=${encodeURIComponent(movieId)}`,{method:saved?"POST":"DELETE"}); }
export async function getWatched() { return request("/watched"); }
export async function markWatched(movieId) { return request("/watched",{method:"POST",body:form({movieId,score:0})}); }
export async function submitFeedback(values) { return request("/feedback",{method:"POST",body:form(values)}); }
export async function getCatalog({search="",page=1,genre="",sort="popularity.desc",genres=[]}={}) {
  const qs=new URLSearchParams({page:String(page),sort});
  if(search)qs.set("search",search);
  if(genre)qs.set("genre",genre);
  const raw=await request(`/catalog?${qs}`);
  const mapped=raw.results.map((m)=>mapTmdbMovie(m,genres));
  const stored=[];
  for(const movie of mapped){
    const result=await request("/catalog/import",{
      method:"POST",
      body:form({tmdbId:movie.tmdbId,title:movie.title,year:movie.year,rating:movie.rating,overview:movie.overview,poster:movie.poster,genres:movie.genre.join("|")})
    });
    stored.push(result);
  }
  return {...raw,results:mapped.map((movie,i)=>({...movie,id:stored[i].id}))};
}
export async function getCatalogGenres() { return request("/catalog/genres"); }
export async function getCatalogMovie(tmdbId) { return request(`/catalog/movie/${encodeURIComponent(tmdbId)}`); }
export async function getLocalMovie(id) { return request(`/movies/${encodeURIComponent(id)}`); }
export const tmdbImage = (path,size="w500") => path ? `https://image.tmdb.org/t/p/${size}${path}` : "/poster-placeholder.svg";
export const mapTmdbMovie = (m,genres=[]) => ({id:m.id,tmdbId:m.id,title:m.title||m.name,poster:tmdbImage(m.poster_path),rating:Number(m.vote_average||0).toFixed(1),runtime:m.runtime||null,genre:m.genres?.map(g=>typeof g==="string"?g:g.name)||m.genre_ids?.map(id=>genres.find(g=>g.id===id)?.name).filter(Boolean)||[],year:Number((m.release_date||"").slice(0,4))||null,overview:m.overview||"No synopsis is available yet."});
