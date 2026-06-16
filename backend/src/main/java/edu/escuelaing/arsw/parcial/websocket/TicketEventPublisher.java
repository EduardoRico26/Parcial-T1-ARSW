package main.java.edu.escuelaing.arsw.parcial.websocket;


import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;



@Component
public class TicketEventPublisher {


private final SimpMessagingTemplate template;



public TicketEventPublisher(
SimpMessagingTemplate template){

this.template=template;

}



public void publish(Object event){

template.convertAndSend(
"/topic/tickets",
event);

}


}
