package cinemood.model;

public record ReviewRecord(long id,long userId,String author,int score,String text,String date,int helpful,boolean own,boolean spoiler) {}
