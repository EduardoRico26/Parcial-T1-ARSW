package main.java.edu.escuelaing.arsw.parcial.controller;



import org.springframework.web.bind.annotation.*;


import main.java.edu.escuelaing.arsw.parcial.model.Ticket;
import main.java.edu.escuelaing.arsw.parcial.service.TicketService;




@RestController
@RequestMapping("/tickets")

@CrossOrigin("*")

public class TicketController {


private TicketService service;



public TicketController(
TicketService service){

this.service=service;

}



@PostMapping

public Ticket create(
@RequestParam String serviceName){


return service.createTicket(serviceName);

}




@GetMapping("/next")

public Ticket next(){


return service.callNext();

}



@GetMapping

public Object all(){

return service.getTickets();

}


}