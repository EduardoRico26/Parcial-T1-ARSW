package main.java.edu.escuelaing.arsw.parcial.model;


public class Ticket {


private String ticketId;

private String service;

private TicketStatus status;



public Ticket(
String ticketId,
String service){

this.ticketId=ticketId;
this.service=service;
this.status=TicketStatus.CREATED;

}


public String getTicketId(){
return ticketId;
}


public String getService(){
return service;
}


public TicketStatus getStatus(){
return status;
}


public void call(){

this.status=TicketStatus.CALLED;

}


}
