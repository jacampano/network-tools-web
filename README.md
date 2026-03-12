# network-tools-web

Aplicacion web `Spring Boot + Thymeleaf` para diagnostico de conectividad y pruebas de cliente dentro de un namespace (por ejemplo en OpenShift).

## Funcionalidades

### 1) Network Tools Console
- `PING` con numero de intentos.
- `TRACEROUTE` con:
  - numero maximo de saltos
  - timeout por salto
- `NSLOOKUP`.
- `TCP_CHECK` (`nc -vz host puerto`).

### 2) Clientes
- `LDAP`:
  - host, puerto, timeout
  - base DN, bind DN/password opcionales
  - filtro de busqueda
  - SSL o StartTLS
- `CORREO (SMTP)`:
  - host, puerto, timeout
  - usuario/password opcionales
  - SSL o STARTTLS
- `BBDD (JDBC)`:
  - motores: `Oracle`, `MySQL`, `Postgres`, `SQL Server`
  - formulario adaptado por motor
  - prueba de conexion JDBC

## Seguridad y control
- Lista blanca de comandos de red (sin shell libre).
- Validacion de entradas en formularios.
- Timeout de ejecucion configurable en `application.yml`:
  - `app.exec.timeout-seconds`
- Contenedor ejecutado sin root (`USER 1001`).

## Trazas y observabilidad
- Se registran en logs las acciones principales:
  - inicio y fin de diagnosticos de red
  - inicio y fin de pruebas LDAP/SMTP/BBDD
  - errores de validacion, timeout y fallos de conexion
- No se registran credenciales sensibles (passwords) en logs.

## Requisitos
- Java 17
- Maven 3.9+
- Docker (opcional)

## Ejecutar en local
```bash
mvn spring-boot:run
```

Aplicacion disponible en `http://localhost:8080`.

## Ejecutar tests
```bash
mvn test
```

## Construir jar
```bash
mvn package
```

## Construir imagen Docker
```bash
docker build -t network-tools-web:dev .
```

## Ejecutar contenedor
```bash
docker run --rm -p 8080:8080 network-tools-web:dev
```

## Herramientas de red incluidas en la imagen
- `iputils-ping`
- `traceroute`
- `dnsutils`
- `telnet`
- `netcat-openbsd`
