package cinemood.server;

import cinemood.model.*;
import cinemood.service.*;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class CineMoodServer {
    private final MovieRepository repository=new MovieRepository();
    private final MovieService service=new MovieService();
    private final AuthService auth=new AuthService();
    private final TmdbClient tmdb=new TmdbClient();
    public void start(int port)throws IOException{HttpServer server=HttpServer.create(new InetSocketAddress(port),0);server.createContext("/api/",this::handle);server.setExecutor(Executors.newFixedThreadPool(8));server.start();System.out.println("CineMood API listening on http://localhost:"+port);}
    private void handle(HttpExchange x)throws IOException{
        cors(x);if("OPTIONS".equals(x.getRequestMethod())){x.sendResponseHeaders(204,-1);return;}
        try{String path=x.getRequestURI().getPath(),method=x.getRequestMethod();Map<String,String> q=params(x);
            if(path.equals("/api/auth/signup")&&method.equals("POST")){Map<String,String> p=body(x);auth.register(p.get("name"),p.get("email"),p.getOrDefault("password","").toCharArray());json(x,201,"{\"message\":\"Account created. You can sign in now.\"}");return;}
            if(path.equals("/api/auth/login")&&method.equals("POST")){Map<String,String> p=body(x);AuthSession s=auth.login(p.get("email"),p.getOrDefault("password","").toCharArray());json(x,200,"{\"token\":"+quote(s.token())+",\"user\":"+accountJson(s.account())+"}");return;}
            if(path.equals("/api/auth/logout")&&method.equals("POST")){auth.logout(bearer(x));json(x,200,"{\"signedOut\":true}");return;}
            if(path.equals("/api/auth/me")&&method.equals("GET")){Account a=requireUser(x);json(x,200,accountJson(a));return;}
            if(path.equals("/api/catalog")&&method.equals("GET")){String raw=tmdb.search(q.get("search"),positive(q.get("page"),1),q.get("sort"),q.get("genre"),q.get("language"),q.get("region"));json(x,200,raw);return;}
            if(path.equals("/api/catalog/genres")&&method.equals("GET")){json(x,200,tmdb.genres(q.get("language")));return;}
            if(path.startsWith("/api/catalog/movie/")&&method.equals("GET")){json(x,200,tmdb.movie(Long.parseLong(path.substring("/api/catalog/movie/".length()))));return;}
            if(path.equals("/api/catalog/import")&&method.equals("POST")){Map<String,String> p=body(x);long localId=repository.importTmdbMovie(positiveLong(p.get("tmdbId"),0),p.getOrDefault("title","").trim(),nullableInt(p.get("year")),Double.parseDouble(p.getOrDefault("rating","0")),p.getOrDefault("overview","").trim(),p.get("poster"),p.getOrDefault("genres","").isBlank()?List.of():Arrays.asList(p.get("genres").split("\\|")));json(x,200,"{\"id\":"+localId+"}");return;}
            if(path.equals("/api/movies")&&method.equals("GET")){json(x,200,service.search(q.getOrDefault("search","")).stream().map(CineMoodServer::movieJson).collect(Collectors.joining(",","[","]")));return;}
            if(path.startsWith("/api/movies/")&&method.equals("GET")){long id=Long.parseLong(path.substring("/api/movies/".length()));Movie m=repository.findById(id);if(m==null){json(x,404,"{\"error\":\"Movie not found.\"}");return;}json(x,200,movieJson(new Movie(m.id(),m.title(),m.year(),m.runtime(),m.rating(),m.synopsis(),m.poster(),repository.genreNames(id),m.tmdbId())));return;}
            if(path.equals("/api/reviews")&&method.equals("GET")){long id=positiveLong(q.get("movieId"),0);Account u=auth.authenticate(bearer(x));List<ReviewRecord> rows=repository.reviews(id,u==null?0:u.id(),Math.min(50,positive(q.get("limit"),20)),Math.max(0,positive(q.get("offset"),0)));json(x,200,rows.stream().map(CineMoodServer::reviewJson).collect(Collectors.joining(",","[","]")));return;}
            if(path.equals("/api/reviews")&&method.equals("POST")){Account u=requireUser(x);Map<String,String> p=body(x);int score=integer(p,"score");long id=positiveLong(p.get("movieId"),0);String text=p.getOrDefault("text","").trim();if(score<1||score>5||id<1||text.isBlank()||text.length()>1200)throw new IllegalArgumentException("A review needs a movie, a rating from 1 to 5, and 1 to 1200 characters.");repository.saveReview(u.id(),id,score,text,Boolean.parseBoolean(p.getOrDefault("spoiler","false")));json(x,201,"{\"saved\":true}");return;}
            if(path.startsWith("/api/reviews/")&&method.equals("DELETE")){Account u=requireUser(x);long id=Long.parseLong(path.substring("/api/reviews/".length()));boolean deleted=repository.deleteReview(u.id(),id);json(x,deleted?200:404,"{\"deleted\":"+deleted+"}");return;}
            if(path.startsWith("/api/reviews/")&&path.endsWith("/helpful")&&method.equals("POST")){Account u=requireUser(x);String id=path.substring("/api/reviews/".length(),path.length()-"/helpful".length());repository.voteReview(u.id(),Long.parseLong(id),true);json(x,200,"{\"saved\":true}");return;}
            if(path.startsWith("/api/reviews/")&&path.endsWith("/report")&&method.equals("POST")){Account u=requireUser(x);String id=path.substring("/api/reviews/".length(),path.length()-"/report".length());String reason=body(x).getOrDefault("reason","").trim();if(reason.isBlank()||reason.length()>500)throw new IllegalArgumentException("Add a short reason for the report.");repository.reportReview(u.id(),Long.parseLong(id),reason);json(x,201,"{\"reported\":true}");return;}
            if(path.equals("/api/feedback")&&method.equals("POST")){Map<String,String> p=body(x);String subject=p.getOrDefault("subject","").trim(),message=p.getOrDefault("message","").trim(),category=p.getOrDefault("category","other");if(!Set.of("idea","bug","experience","other").contains(category)||subject.isBlank()||subject.length()>120||message.isBlank()||message.length()>2000)throw new IllegalArgumentException("Choose a feedback type, add a subject, and keep the message under 2000 characters.");Account u=auth.authenticate(bearer(x));repository.saveFeedback(u==null?null:u.id(),category,subject,message);json(x,201,"{\"saved\":true}");return;}
            if(path.equals("/api/watched")&&method.equals("GET")){Account u=requireUser(x);json(x,200,repository.watchedIds(u.id()).toString());return;}
            if(path.startsWith("/api/library/")&&method.equals("GET")){Account u=requireUser(x);String collection=path.substring("/api/library/".length());if(!Set.of("favorites","watchlist","watch_history").contains(collection))throw new IllegalArgumentException("Unknown collection.");json(x,200,repository.moviesByIds(u.id(),collection).stream().map(CineMoodServer::movieJson).collect(Collectors.joining(",","[","]")));return;}
            if(path.equals("/api/watched")&&method.equals("POST")){Account u=requireUser(x);Map<String,String> p=body(x);repository.markWatched(u.id(),positiveLong(p.get("movieId"),0),integer(p,"score"));json(x,200,"{\"saved\":true}");return;}
            if((path.equals("/api/favorites")||path.equals("/api/watchlist"))&&method.equals("GET")){Account u=requireUser(x);json(x,200,repository.collectionIds(path.endsWith("favorites")?"favorites":"watchlist",u.id()).toString());return;}
            if((path.equals("/api/favorites")||path.equals("/api/watchlist"))&&(method.equals("POST")||method.equals("DELETE"))){Account u=requireUser(x);repository.setCollection(path.endsWith("favorites")?"favorites":"watchlist",u.id(),positiveLong(q.get("movieId"),0),method.equals("POST"));json(x,200,"{\"saved\":"+method.equals("POST")+"}");return;}
            if(path.equals("/api/reports/genres")&&method.equals("GET")){json(x,200,repository.genreReport().stream().map(r->"{\"genre\":"+quote(r[0])+",\"count\":"+r[1]+",\"averageRating\":"+r[2]+"}").collect(Collectors.joining(",","[","]")));return;}
            if(path.equals("/api/reports/reviews")&&method.equals("GET")){json(x,200,repository.topReviews().stream().map(r->"{\"title\":"+quote(r[0])+",\"count\":"+r[1]+",\"averageScore\":"+r[2]+"}").collect(Collectors.joining(",","[","]")));return;}
            json(x,404,"{\"error\":\"Route not found\"}");
        }catch(UnauthorizedException e){json(x,401,"{\"error\":\"Please sign in to continue.\"}");}catch(SQLIntegrityConstraintViolationException e){json(x,409,"{\"error\":\"An account with this email already exists.\"}");}catch(IllegalArgumentException e){json(x,400,"{\"error\":"+quote(e.getMessage())+"}");}catch(IllegalStateException e){json(x,503,"{\"error\":"+quote(e.getMessage())+"}");}catch(SQLException e){System.err.println("Database request failed: "+e.getMessage());json(x,503,"{\"error\":\"Database unavailable. Check the MySQL setup and server configuration.\"}");}catch(Exception e){System.err.println("Request failed: "+e.getMessage());json(x,500,"{\"error\":\"CineMood could not complete this request. Please try again.\"}");}
    }
    private Account requireUser(HttpExchange x)throws SQLException{Account a=auth.authenticate(bearer(x));if(a==null)throw new UnauthorizedException();return a;}
    private static final class UnauthorizedException extends RuntimeException{}
    private static String bearer(HttpExchange x){String h=x.getRequestHeaders().getFirst("Authorization");return h!=null&&h.startsWith("Bearer ")?h.substring(7):null;}
    private static String accountJson(Account a){return "{\"id\":"+a.id()+",\"name\":"+quote(a.name())+",\"email\":"+quote(a.email())+",\"role\":"+quote(a.role())+"}";}
    private static String reviewJson(ReviewRecord r){return "{\"id\":"+r.id()+",\"userId\":"+r.userId()+",\"name\":"+quote(r.author())+",\"score\":"+r.score()+",\"text\":"+quote(r.text())+",\"date\":"+quote(r.date())+",\"helpful\":"+r.helpful()+",\"own\":"+r.own()+",\"spoiler\":"+r.spoiler()+"}";}
    private static String movieJson(Movie m){String genres=m.genres().stream().map(CineMoodServer::quote).collect(Collectors.joining(",","[","]"));return "{\"id\":"+m.id()+",\"tmdbId\":"+num(m.tmdbId())+",\"title\":"+quote(m.title())+",\"year\":"+num(m.year())+",\"runtime\":"+num(m.runtime())+",\"rating\":"+(m.rating()==null?"null":m.rating())+",\"overview\":"+quote(m.synopsis())+",\"poster\":"+quote(m.poster())+",\"genre\":"+genres+"}";}
    private static String num(Number n){return n==null?"null":n.toString();}
    private static int positive(String value,int fallback){try{int n=Integer.parseInt(value);return n>0?n:fallback;}catch(Exception e){return fallback;}}
    private static Integer nullableInt(String value){try{return value==null||value.isBlank()?null:Integer.valueOf(value);}catch(NumberFormatException e){return null;}}
    private static long positiveLong(String value,long fallback){try{long n=Long.parseLong(value);return n>0?n:fallback;}catch(Exception e){return fallback;}}
    private static int integer(Map<String,String> p,String k){return Integer.parseInt(Objects.requireNonNull(p.get(k),"Missing "+k));}
    private static String quote(String s){if(s==null)return "null";StringBuilder b=new StringBuilder("\"");for(char c:s.toCharArray())switch(c){case '"'->b.append("\\\"");case '\\'->b.append("\\\\");case '\n'->b.append("\\n");case '\r'->b.append("\\r");case '\t'->b.append("\\t");default->{if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}}return b.append('"').toString();}
    private static Map<String,String> params(HttpExchange x){return decode(x.getRequestURI().getRawQuery());}
    private static Map<String,String> body(HttpExchange x)throws IOException{byte[] bytes=x.getRequestBody().readNBytes(65537);if(bytes.length>65536)throw new IllegalArgumentException("Request body is too large.");return decode(new String(bytes,StandardCharsets.UTF_8));}
    private static Map<String,String> decode(String raw){Map<String,String> out=new HashMap<>();if(raw!=null)for(String part:raw.split("&")){String[] v=part.split("=",2);out.put(URLDecoder.decode(v[0],StandardCharsets.UTF_8),v.length>1?URLDecoder.decode(v[1],StandardCharsets.UTF_8):"");}return out;}
    private static void cors(HttpExchange x){x.getResponseHeaders().set("Access-Control-Allow-Origin","*");x.getResponseHeaders().set("Access-Control-Allow-Methods","GET,POST,PUT,DELETE,OPTIONS");x.getResponseHeaders().set("Access-Control-Allow-Headers","Content-Type,Authorization");x.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");}
    private static void json(HttpExchange x,int status,String value)throws IOException{byte[] b=value.getBytes(StandardCharsets.UTF_8);x.sendResponseHeaders(status,b.length);try(OutputStream o=x.getResponseBody()){o.write(b);}}
}
