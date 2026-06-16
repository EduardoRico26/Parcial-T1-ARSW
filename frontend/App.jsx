import {useEffect,useState} from "react";
import axios from "axios";
import {Client} from "@stomp/stompjs";


function App(){


    const [current,setCurrent]=useState(null);
    const [ticket,setTicket]=useState(null);



    useEffect(()=>{


    const client =
    new Client({

    brokerURL:
    "ws://localhost:8080/ws",

    onConnect:()=>{


    client.subscribe(
    "/topic/tickets",

    message=>{

    setCurrent(
    JSON.parse(message.body)
    );

    }

    );


    }

    });



    client.activate();



    return ()=>client.deactivate();



    },[]);





    async function create(){


    let response =
    await axios.post(
    "http://localhost:8080/tickets?serviceName=General"
    );



    setTicket(response.data);



    }




    async function next(){


    await axios.get(
    "http://localhost:8080/tickets/next"
    );


    }



    return (

    <div>


    <h1>
        Sistema de Turnos
    </h1>


    <button onClick={create}>
        Tomar turno
    </button>


    <button onClick={next}>
        Llamar siguiente
    </button>



    <h2>
        Mi ticket
    </h2>


    {
    ticket &&
    <p>
    {ticket.ticketId}
    </p>
    }



    <h2>
        Turno llamado
    </h2>


    {
    current &&
    <p>
        {current.ticketId}
        -
        {current.status}

    </p>
    }



    </div>


    );


}


export default App;