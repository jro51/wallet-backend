# Walllet API - Backend

API RESTful desarrollada con **Spring Boot** para la gestión de finanzas personales, control de ingresos/gastos por categorías y administración de gastos grupales.

---

## Tecnologías Utilizadas

* **Lenguaje:** Java 21
* **Framework:** Spring Boot 3.x
* **Seguridad:** Spring Security + JWT (JSON Web Tokens)
* **Base de Datos:** PostgreSQL
* **ORM:** Spring Data JPA / Hibernate
* **Validaciones:** Jakarta Validation (Bean Validation)
* **Pruebas Unitarias:** JUnit 5, Mockito
* **Construcción y Dependencias:** Maven
* **Otras Herramientas:** Lombok

---

## Arquitectura del Proyecto

El proyecto sigue una arquitectura en capas limpia (*Layered Architecture*):

* **`controllers`**: Expone los endpoints REST y gestiona las peticiones HTTP.
* **`services`**: Contiene la lógica de negocio y reglas del sistema.
* **`repositories`**: Interfaz de acceso a la base de datos (Spring Data JPA).
* **`entities`**: Modelos de datos persistentes en PostgreSQL.
* **`dto`**: Objetos de transferencia de datos para desacoplar las entidades de la API.
* **`security`**: Configuración de autenticación, filtros y generación de tokens JWT.

---

## Requisitos Previos

Asegúrate de contar con lo siguiente instalado en tu entorno local:

* **JDK 21** o superior
* **Maven 3.8+**
* **PostgreSQL** corriendo en local o en un contenedor Docker

---

## Configuración y Ejecución

1. **Clonar el repositorio:**
   ```bash
   git clone [https://github.com/jro51/wallet-backend.git](https://github.com/jro51/wallet-backend.git)
   cd wallet-backend