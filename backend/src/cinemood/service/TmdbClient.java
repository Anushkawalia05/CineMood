package cinemood.service;

import cinemood.db.Database;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.Duration;
import java.util.Map;

public class TmdbClient {
    private static final String ROOT="https://api.themoviedb.org/3";
    private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public String search(String query,int page,String sort,String genre,String language,String region)throws Exception {
        if(page<1||page>500)throw new IllegalArgumentException("Page must be between 1 and 500.");
        if(query!=null&&query.trim().length()>120)throw new IllegalArgumentException("Keep movie searches under 120 characters.");
        String lang=valid(language,"en-US",64),watchRegion=valid(region,System.getenv().getOrDefault("CINEMOOD_TMDB_REGION","IN"),8);
        String path,parameters;
        if(query!=null&&!query.isBlank()) {
            path="search/movie";parameters="query="+encode(query.trim())+"&include_adult=false&language="+encode(lang)+"&page="+page+"&region="+encode(watchRegion);
        } else {
            path="discover/movie";String safeSort=sort==null?"popularity.desc":sort;
            if(!java.util.Set.of("popularity.desc","vote_average.desc","primary_release_date.desc","revenue.desc").contains(safeSort))safeSort="popularity.desc";
            parameters="include_adult=false&language="+encode(lang)+"&page="+page+"&region="+encode(watchRegion)+"&sort_by="+encode(safeSort)+"&vote_count.gte=10";
            if(genre!=null&&genre.matches("\\d{1,4}"))parameters+="&with_genres="+genre;
            parameters+="&watch_region="+encode(watchRegion);
        }
        return cached("catalog:"+path+":"+parameters,URI.create(ROOT+"/"+path+"?"+parameters));
    }
    public String genres(String language)throws Exception {
        String lang=valid(language,"en-US",64);return cached("genres:"+lang,URI.create(ROOT+"/genre/movie/list?language="+encode(lang)));
    }
    public String movie(long id)throws Exception {
        if(id<1)throw new IllegalArgumentException("Movie id must be positive.");
        return cached("movie:"+id,URI.create(ROOT+"/movie/"+id+"?append_to_response=credits,videos,release_dates"));
    }
    private String cached(String key,URI uri)throws Exception {
        String value=cacheGet(key);if(value!=null)return value;
        String token=System.getenv("TMDB_READ_ACCESS_TOKEN");if(token==null||token.isBlank())throw new IllegalStateException("TMDB_READ_ACCESS_TOKEN is not configured.");
        HttpRequest request=HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(20)).header("Authorization","Bearer "+token).header("Accept","application/json").GET().build();
        HttpResponse<String> response=client.send(request,HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if(response.statusCode()==429)throw new IOException("Movie catalogue is busy. Please try again shortly.");
        if(response.statusCode()<200||response.statusCode()>=300)throw new IOException("Movie catalogue request failed with status "+response.statusCode()+".");
        cachePut(key,response.body());return response.body();
    }
    private String cacheGet(String key)throws SQLException {
        String sql="SELECT payload FROM catalog_cache WHERE cache_key=? AND expires_at>CURRENT_TIMESTAMP";
        try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement(sql)){p.setString(1,key);try(ResultSet r=p.executeQuery()){return r.next()?r.getString(1):null;}}
    }
    private void cachePut(String key,String payload)throws SQLException {
        String sql="INSERT INTO catalog_cache(cache_key,payload,expires_at) VALUES(?,?,DATE_ADD(CURRENT_TIMESTAMP,INTERVAL 6 HOUR)) ON DUPLICATE KEY UPDATE payload=VALUES(payload),cached_at=CURRENT_TIMESTAMP,expires_at=VALUES(expires_at)";
        try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement(sql)){p.setString(1,key);p.setString(2,payload);p.executeUpdate();}
    }
    private static String encode(String value){return URLEncoder.encode(value,StandardCharsets.UTF_8);}
    private static String valid(String value,String fallback,int max){String result=value==null||value.isBlank()?fallback:value.trim();return result.length()>max?fallback:result;}
}
