package cinemood.service;

import cinemood.model.Movie;
import java.util.ArrayDeque;
import java.util.List;

/** Small guarded-block producer/consumer example for the concurrency viva. */
public class MovieQueueDemo {
    private final ArrayDeque<Movie> queue=new ArrayDeque<>();
    private final int capacity=2;
    private boolean finished;

    private synchronized void publish(Movie movie)throws InterruptedException {
        while(queue.size()>=capacity) wait();
        queue.addLast(movie);notifyAll();
    }
    private synchronized Movie take()throws InterruptedException {
        while(queue.isEmpty()&&!finished) wait();
        if(queue.isEmpty())return null;
        Movie movie=queue.removeFirst();notifyAll();return movie;
    }
    private synchronized void finish(){finished=true;notifyAll();}

    public void run(List<Movie> movies)throws InterruptedException {
        Thread producer=new Thread(()->{
            try{for(Movie movie:movies)publish(movie);}
            catch(InterruptedException e){Thread.currentThread().interrupt();}
            finally{finish();}
        },"movie-producer");
        Thread consumer=new Thread(new Runnable(){
            @Override public void run(){
                try{Movie movie;while((movie=take())!=null)System.out.println("Consumer processed: "+movie.title());}
                catch(InterruptedException e){Thread.currentThread().interrupt();}
            }
        },"movie-consumer");
        producer.start();consumer.start();producer.join();consumer.join();
    }
}
