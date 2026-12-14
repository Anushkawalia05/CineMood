package cinemood;

import cinemood.model.Movie;
import cinemood.server.CineMoodServer;
import cinemood.service.MovieRepository;
import cinemood.service.MovieService;
import cinemood.service.MovieQueueDemo;
import java.io.*;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class CineMood {
    private final MovieRepository repository=new MovieRepository();
    private final MovieService service=new MovieService();
    private final Scanner input=new Scanner(System.in);
    public static void main(String[] args)throws Exception {
        if(args.length>0 && args[0].equalsIgnoreCase("--api")){new CineMoodServer().start(Integer.parseInt(System.getenv().getOrDefault("CINEMOOD_PORT","8080")));return;}
        if(args.length>1 && args[0].equalsIgnoreCase("--import-csv")){new CineMood().importCsv(Path.of(args[1]));return;}
        new CineMood().run();
    }
    private void run(){
        boolean running=true;
        while(running){
            System.out.println("\n=== CineMood Movie Library ===\n1 List/search movies\n2 Add movie\n3 Update movie\n4 Delete movie\n5 Genre report\n6 Mark a movie watched\n7 Import CSV\n8 Export CSV\n9 Producer-consumer thread demo\n10 Start HTTP API\n0 Exit");
            switch(readInt("Choose: ")){
                case 1->listMovies();case 2->addMovie();case 3->updateMovie();case 4->deleteMovie();case 5->genreReport();case 6->markWatched();case 7->importCsv();case 8->exportCsv();case 9->threadDemo();case 10->startApi();case 0->running=false;default->System.out.println("Choose a menu number from 0 to 10.");
            }
        }
    }
    private void listMovies(){try{String query=read("Search title (blank for all): ");List<Movie> movies=service.search(query);movies.stream().forEach(m->System.out.printf("%d | %s (%s) | %s min | %s/10%n",m.id(),m.title(),m.year(),m.runtime(),m.rating()));System.out.println(movies.size()+" movie(s).");}catch(Exception e){showError(e);}}
    private void addMovie(){try{long id=service.add(read("Title: "),readInt("Release year: "),readInt("Runtime minutes: "),readDouble("Catalogue rating (0-10): "),read("Synopsis: "));System.out.println("Saved movie #"+id);}catch(Exception e){showError(e);}}
    private void updateMovie(){try{long id=readLong("Movie id: ");String title=read("New title: ");int year=readInt("Release year: ");int runtime=readInt("Runtime: ");double rating=readDouble("Rating: ");String synopsis=read("Synopsis: ");System.out.println(service.update(id,title,year,runtime,rating,synopsis)?"Movie updated.":"No movie found.");}catch(Exception e){showError(e);}}
    private void deleteMovie(){try{long id=readLong("Movie id to delete: ");System.out.println(service.delete(id)?"Movie deleted.":"No movie found.");}catch(Exception e){showError(e);}}
    private void genreReport(){try{service.reportLines().forEach(System.out::println);}catch(Exception e){showError(e);}}
    private void threadDemo(){try{new MovieQueueDemo().run(service.search(""));}catch(Exception e){showError(e);}}
    private void markWatched(){try{repository.markWatched(1,readLong("Movie id: "),readInt("Your rating (1-5, or 0 for none): "));System.out.println("Watch history saved.");}catch(Exception e){showError(e);}}
    private void exportCsv(){String requested=read("Output CSV path (default backend/data/movies.csv): ");Path path=Path.of(requested.isBlank()?"backend/data/movies.csv":requested);try{List<Movie> movies=service.search("");Files.createDirectories(path.toAbsolutePath().getParent());try(BufferedWriter w=Files.newBufferedWriter(path)){w.write("title,year,runtime,rating,synopsis,genres\n");for(Movie m:movies)w.write(csv(m.title())+","+m.year()+","+m.runtime()+","+m.rating()+","+csv(m.synopsis())+","+csv(String.join("|",repository.genreNames(m.id())))+"\n");}System.out.println("Exported "+movies.size()+" movies to "+path);}catch(Exception e){showError(e);}}
    private void importCsv(){importCsv(Path.of(read("CSV path: ")));}
    private void importCsv(Path path){try(BufferedReader reader=Files.newBufferedReader(path)){String line;int row=0,loaded=0,skipped=0;while((line=reader.readLine())!=null){row++;if(row==1&&line.toLowerCase(Locale.ROOT).startsWith("title,"))continue;List<String> cells=parseCsv(line);if(cells.size()<5){System.out.println("Skipped malformed row "+row);skipped++;continue;}try{List<String> genres=cells.size()>5&&!cells.get(5).isBlank()?Arrays.asList(cells.get(5).split("\\|")):List.of();service.importCatalogMovie(cells.get(0),Integer.parseInt(cells.get(1)),Integer.parseInt(cells.get(2)),Double.parseDouble(cells.get(3)),cells.get(4),genres);loaded++;}catch(Exception e){skipped++;}}System.out.println("Imported or refreshed "+loaded+" movie(s); skipped "+skipped+" invalid row(s).");}catch(Exception e){showError(e);}}
    private String lastAnswer="";
    private String read(String prompt){System.out.print(prompt);lastAnswer=input.nextLine().trim();return lastAnswer;}
    private int readInt(String prompt){return Integer.parseInt(read(prompt));}
    private long readLong(String prompt){return Long.parseLong(read(prompt));}
    private double readDouble(String prompt){return Double.parseDouble(read(prompt));}
    private void startApi(){try{new CineMoodServer().start(Integer.parseInt(System.getenv().getOrDefault("CINEMOOD_PORT","8080")));System.out.println("API is running. Stop the process with Ctrl+C.");}catch(Exception e){showError(e);}}
    private void showError(Exception e){System.out.println("Could not complete the operation: "+e.getMessage());}
    private String csv(String s){return "\""+Objects.toString(s,"").replace("\"","\"\"")+"\"";}
    private List<String> parseCsv(String line){List<String> cells=new ArrayList<>();StringBuilder cell=new StringBuilder();boolean quoted=false;for(int i=0;i<line.length();i++){char c=line.charAt(i);if(c=='"'){if(quoted&&i+1<line.length()&&line.charAt(i+1)=='"'){cell.append('"');i++;}else quoted=!quoted;}else if(c==','&&!quoted){cells.add(cell.toString());cell.setLength(0);}else cell.append(c);}cells.add(cell.toString());return cells;}
}
