# network-tools-web

Aplicacion Spring Boot + Thymeleaf para ejecutar diagnosticos de red de forma controlada dentro de un contenedor.

## Funcionalidades iniciales
- `PING`
- `TRACEROUTE`
- `NSLOOKUP`
- `TCP_CHECK` (via `nc -vz host puerto`)

## Seguridad aplicada
- Lista blanca de comandos (no hay ejecucion libre)
- Validacion de entrada (host/IP, puerto, intentos)
- Timeout global configurable (`app.exec.timeout-seconds`)
- Proceso sin privilegios root en el contenedor

## Ejecutar en local
```bash
mvn spring-boot:run
```

## Construir imagen
```bash
docker build -t network-tools-web:dev .
```

## Ejecutar contenedor
```bash
docker run --rm -p 8080:8080 network-tools-web:dev
```

Abre `http://localhost:8080`.
