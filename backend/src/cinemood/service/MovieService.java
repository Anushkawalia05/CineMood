package cinemood.service;

import cinemood.model.Movie;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class MovieService {
    private final MovieRepository repository = new MovieRepository();
    public List<Movie> search(String query) throws SQLException {
        String safeQuery = query == null ? "" : query.trim();
        if (safeQuery.length() > 100) throw new MovieValidationException("Search text must be at most 100 characters.");
        return repository.findAll(safeQuery);
    }
    public long add(String title,int year,int runtime,double rating,String synopsis) throws SQLException {
        validate(title,year,runtime,rating); return repository.create(title.trim(),year,runtime,rating,synopsis == null ? "" : synopsis.trim());
    }
    public long importCatalogMovie(String title,int year,int runtime,double rating,String synopsis,List<String> genres) throws SQLException {
        validate(title,year,runtime,rating);
        long id=repository.upsertCatalogMovie(title.trim(),year,runtime,rating,synopsis == null ? "" : synopsis.trim());
        repository.addGenres(id,genres);
        return id;
    }
    public boolean update(long id,String title,int year,int runtime,double rating,String synopsis) throws SQLException {
        if(id<1) throw new MovieValidationException("Movie id must be positive."); validate(title,year,runtime,rating);
        return repository.update(id,title.trim(),year,runtime,rating,synopsis == null ? "" : synopsis.trim());
    }
    public boolean delete(long id) throws SQLException { if(id<1)throw new MovieValidationException("Movie id must be positive."); return repository.delete(id); }
    public List<String> reportLines() throws SQLException {
        return repository.genreReport().stream().map(row -> String.format(Locale.ROOT,"%-20s %4s movies   avg catalogue score %s",row[0],row[1],row[2])).collect(Collectors.toList());
    }
    private void validate(String title,int year,int runtime,double rating) {
        if(title==null || title.isBlank() || title.length()>180)throw new MovieValidationException("Title is required (maximum 180 characters).");
        if(year<1888||year>2100)throw new MovieValidationException("Year must be between 1888 and 2100.");
        if(runtime<1||runtime>1000)throw new MovieValidationException("Runtime must be between 1 and 1000 minutes.");
        if(rating<0||rating>10)throw new MovieValidationException("Catalogue rating must be from 0 to 10.");
    }
}
