# Parcial-T1-ARSW

mvn spring-boot:run

POST

http://localhost:8080/tickets?serviceName=General

GET

http://localhost:8080/tickets/next

cd backend

mvn spring-boot:run

cd client

javac ConcurrentClient.java

java com.eci.client.ConcurrentClient

npm create vite@latest frontend -- --template react

cd frontend

npm install

npm install @stomp/stompjs sockjs-client axios


SistemaTurnos/
│
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/eci/turnos
│       ├── TurnosApplication.java
│       ├── controller/
│       │     └── TicketController.java
│       ├── service/
│       │     └── TicketService.java
│       ├── websocket/
│       │     ├── WebSocketConfig.java
│       │     └── TicketEventPublisher.java
│       └── model/
│             ├── Ticket.java
│             └── TicketStatus.java
│
├── client/
│   └── ConcurrentClient.java
│
└── frontend/
    └── React app


# Sistema de Turnos en Tiempo Real

## Objetivo

Desarrollar un sistema distribuido para la gestión de turnos en una clínica, permitiendo que los pacientes soliciten un turno desde una aplicación web y puedan visualizar en tiempo real cuál es el turno que está siendo llamado.

El sistema permite:

- Crear turnos para pacientes.
- Generar un identificador único para cada ticket.
- Consultar el estado del turno.
- Llamar el siguiente turno disponible desde recepción.
- Notificar cambios en tiempo real a los clientes conectados.

La solución fue desarrollada utilizando:

- Backend con Spring Boot.
- Comunicación en tiempo real mediante WebSocket.
- Cliente web desarrollado con React.
- Cliente Java concurrente para pruebas de carga.

---

# Arquitectura del Sistema

La solución está dividida en tres componentes principales:

```
                 +----------------+
                 |  React Client  |
                 +----------------+
                         |
                         |
                  HTTP / WebSocket
                         |
                         v
              +---------------------+
              |  Spring Boot Server |
              +---------------------+
                    |          |
                    |          |
             REST API      WebSocket
                    |
                    v
              +-------------+
              | TicketService |
              +-------------+
                    |
                    v
             Cola de Tickets
```

---

# Backend Spring Boot

El backend es responsable de manejar toda la lógica de negocio del sistema de turnos.

Funciones principales:

- Crear nuevos tickets.
- Mantener los turnos pendientes.
- Cambiar el estado de los tickets.
- Publicar eventos en tiempo real.

El backend utiliza una cola concurrente en memoria para almacenar los tickets.

---

# Modelo de Dominio

## Ticket

Representa un turno creado por un paciente.

Atributos:

| Campo | Descripción |
|---|---|
| ticketId | Identificador único del turno |
| service | Servicio solicitado |
| status | Estado actual del ticket |

Estados disponibles:

```java
CREATED
CALLED
```

---

# Servicios Implementados

## TicketService

Responsabilidad:

Gestionar la creación y atención de turnos.

Operaciones principales:

### Crear turno

Genera un identificador único.

Ejemplo:

```
T-a81f2
```

El nuevo ticket queda con estado:

```
CREATED
```

---

### Llamar siguiente turno

La recepción solicita el siguiente turno disponible.

El sistema:

1. Obtiene el ticket más antiguo.
2. Cambia su estado a:

```
CALLED
```

3. Publica el evento a los clientes conectados.

---

# API REST

El backend expone los siguientes endpoints.

---

## Crear turno

```
POST

/tickets?serviceName=General
```

Ejemplo:

Respuesta:

```json
{
 "ticketId":"T-a8",
 "service":"General",
 "status":"CREATED"
}
```

---

## Llamar siguiente turno

```
GET

/tickets/next
```

Ejemplo:

```json
{
 "ticketId":"T-a8",
 "service":"General",
 "status":"CALLED"
}
```

---

## Consultar turnos

```
GET

/tickets
```

Retorna los tickets pendientes.

---

# Comunicación en Tiempo Real

Para evitar que los clientes tengan que recargar la página, se implementó WebSocket utilizando STOMP.

El servidor publica eventos cuando un turno cambia.

Canal:

```
/topic/tickets
```

Ejemplo de evento:

```json
{
 "ticketId":"T-a8",
 "service":"General",
 "status":"CALLED"
}
```

Todos los clientes conectados reciben automáticamente la actualización.

---

# Cliente React

El frontend permite:

- Solicitar un turno.
- Visualizar el ticket generado.
- Mostrar el turno actualmente llamado.
- Recibir actualizaciones en tiempo real.

La comunicación se realiza mediante:

- HTTP para crear solicitudes.
- WebSocket para recibir eventos.

---

# Cliente Java Concurrente

Se implementó un cliente concurrente para simular múltiples pacientes solicitando turnos al mismo tiempo.

Características:

- Uso de múltiples hilos.
- Creación simultánea de tickets.
- Medición de tiempos.
- Reporte de errores.

---

## Ejecución Cliente Concurrente

Ejemplo:

```
Solicitudes: 50

Tickets creados: 50

Errores: 0

Tiempo total: 870 ms

Tiempo promedio: 120 ms
```

Esto permite validar que el backend puede atender múltiples solicitudes concurrentes.

---

# Ejecución del Proyecto

## Backend

Ingresar a:

```
backend
```

Ejecutar:

```bash
mvn spring-boot:run
```

El servidor inicia en:

```
http://localhost:8080
```

---

## Frontend

Ingresar a:

```
frontend
```

Instalar dependencias:

```bash
npm install
```

Ejecutar:

```bash
npm run dev
```

---

## Cliente Concurrente

Ejecutar:

```bash
java com.eci.client.ConcurrentClient

```

![alt text](imagenes/EV1.png)


---

# Pruebas realizadas

## Escenario 1

Paciente solicita turno.

Resultado:

- Se genera ticket único.
- Estado inicial:

```
CREATED
```

---

## Escenario 2

Paciente se conecta al sistema.

Resultado:

- Recibe eventos cuando cambia el turno llamado.
- No necesita actualizar manualmente la página.

---

## Escenario 3

Recepción llama siguiente turno.

Resultado:

- El ticket más antiguo cambia a:

```
CALLED
```

- Se publica evento:

```
TICKET_CALLED
```

---

# Decisiones Arquitectónicas

Se utilizó una arquitectura basada en eventos debido a la necesidad de actualización en tiempo real.

REST fue utilizado para operaciones tradicionales como creación de tickets.

WebSocket fue utilizado para comunicación asíncrona porque permite enviar información al cliente inmediatamente cuando ocurre un cambio.

---

# Ventajas de la solución

- Actualización en tiempo real.
- Bajo acoplamiento entre cliente y servidor.
- Soporta múltiples clientes conectados.
- Permite crecimiento hacia una arquitectura distribuida.

---

# Posibles mejoras futuras

Para una versión productiva se podría agregar:

- Base de datos persistente.
- Autenticación de usuarios.
- Separación en microservicios.
- Redis para manejo distribuido de eventos.
- Balanceador de carga.
- Dockerización.

---

# Conclusiones

El sistema implementa un modelo distribuido de gestión de turnos donde los usuarios pueden interactuar con la aplicación sin necesidad de consultar constantemente el servidor.

La combinación de Spring Boot, REST y WebSocket permite construir una solución eficiente para sistemas donde la información debe actualizarse en tiempo real.

El cliente concurrente permite validar el comportamiento del sistema bajo múltiples solicitudes simultáneas, demostrando la capacidad del backend para manejar concurrencia.


