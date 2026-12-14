package cinemood.model;

import java.util.List;

public record Movie(long id, String title, Integer year, Integer runtime, Double rating, String synopsis, String poster, List<String> genres, Long tmdbId) {}
