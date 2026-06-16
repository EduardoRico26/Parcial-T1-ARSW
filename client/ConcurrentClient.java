package client;


import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;



public class ConcurrentClient {


    private static final String URL =
            "http://localhost:8080/tickets?serviceName=General";


    private static final AtomicInteger created =
            new AtomicInteger(0);


    private static final AtomicInteger errors =
            new AtomicInteger(0);



    public static void main(String[] args)
            throws Exception {


        int numberOfClients = 50;


        ExecutorService executor =
                Executors.newFixedThreadPool(10);



        List<Long> times =
                new CopyOnWriteArrayList<>();


        long start =
                System.currentTimeMillis();



        for(int i=0;i<numberOfClients;i++){


            executor.submit(() -> {


                long requestStart =
                        System.currentTimeMillis();


                try {


                    createTicket();


                    created.incrementAndGet();



                }catch(Exception e){


                    errors.incrementAndGet();

                }


                long end =
                        System.currentTimeMillis();



                times.add(
                    end-requestStart
                );


            });


        }



        executor.shutdown();


        executor.awaitTermination(
                1,
                TimeUnit.MINUTES
        );



        long total =
                System.currentTimeMillis()
                -start;



        double average =
                times.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0);



        System.out.println(
        "==============================");

        System.out.println(
        " Cliente Concurrente Turnos");


        System.out.println(
        "==============================");



        System.out.println(
        "Solicitudes: "
        + numberOfClients);


        System.out.println(
        "Tickets creados: "
        + created);


        System.out.println(
        "Errores: "
        + errors);



        System.out.println(
        "Tiempo total: "
        + total+" ms");


        System.out.println(
        "Tiempo promedio: "
        + average+" ms");


    }





    private static void createTicket()
            throws Exception {


        HttpClient client =
                HttpClient.newHttpClient();



        HttpRequest request =
                HttpRequest.newBuilder()

                .uri(
                URI.create(URL))

                .timeout(
                Duration.ofSeconds(5))

                .POST(
                HttpRequest.BodyPublishers.noBody())

                .build();




        HttpResponse<String> response =
                client.send(

                request,

                HttpResponse.BodyHandlers.ofString()

                );




        if(response.statusCode()!=200){

            throw new RuntimeException(
                    "Error HTTP");

        }



        System.out.println(
        Thread.currentThread().getName()
        +" -> "
        +response.body());


    }

}
