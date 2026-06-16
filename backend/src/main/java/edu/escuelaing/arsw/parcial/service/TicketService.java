package main.java.edu.escuelaing.arsw.parcial.service;


import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;


import org.springframework.stereotype.Service;


import main.java.edu.escuelaing.arsw.parcial.model.*;
import main.java.edu.escuelaing.arsw.parcial.websocket.TicketEventPublisher;



@Service
public class TicketService {



private Queue<Ticket> queue =
new ConcurrentLinkedQueue<>();


private TicketEventPublisher publisher;



public TicketService(
TicketEventPublisher publisher){

this.publisher=publisher;

}




public Ticket createTicket(
String service){


String id =
"T-"+UUID.randomUUID()
.toString()
.substring(0,2);



Ticket ticket =
new Ticket(id,service);



queue.add(ticket);



return ticket;

}




public Ticket callNext(){


Ticket ticket =
queue.poll();



if(ticket!=null){

ticket.call();


publisher.publish(
ticket);

}


return ticket;


}



public Collection<Ticket> getTickets(){

return queue;

}


}