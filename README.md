# API de Gestión de Franquicias

Una API REST reactiva construida con Spring Boot 3, Java 17, WebFlux y MongoDB. El proyecto permite gestionar franquicias, sucursales y productos de forma completa.

## Requisitos Iniciales - Estado de Implementación

Basado en los requisitos originales, aquí está el estado de cada funcionalidad:

| Característica | Estado | Notas |
|---|---|---|
| ✅ Crear franquicia (POST /franquicias) | Implementado | Funciona correctamente |
| ✅ Agregar sucursal a franquicia | Implementado | Funciona correctamente |
| ✅ Agregar producto a sucursal | Implementado | Funciona correctamente |
| ✅ Eliminar producto | Implementado | Funciona correctamente |
| ✅ Actualizar stock de producto | Implementado | Corregido - funciona sin problemas |
| ✅ Actualizar nombre de producto | Implementado | Corregido - funciona sin problemas |
| ✅ Obtener productos con mayor stock por sucursal | Implementado | Funciona correctamente |
| ✅ Actualizar nombre de franquicia | Implementado | Funciona correctamente |
| ✅ Actualizar nombre de sucursal | Implementado | Funciona correctamente |
| ✅ Frontend mostrando franquicias | Implementado | URL relativa, logs detallados |
| ✅ Dockerfile y docker-compose | Implementado | Con healthcheck para MongoDB |
| ✅ Logging en controlador | Implementado | Todos los endpoints registran actividad |
| ✅ CORS habilitado | Implementado | Acepta peticiones desde cualquier origen |

## Tecnología Utilizada

- **Framework:** Spring Boot 3.3.5
- **Java:** versión 17
- **Base de datos:** MongoDB 7
- **Servidor web:** Netty (WebFlux)
- **Build:** Maven 3.9.9
- **Contenedorización:** Docker y Docker Compose
- **Lenguajes:** Java backend, JavaScript frontend (vanilla)

## Instalación y Ejecución

### Opción 1: Con Docker (Recomendado)

La forma más sencilla es usar Docker Compose. Abre una terminal en la carpeta del proyecto y ejecuta:

```bash
docker compose down -v
docker compose up --build
```

El comando anterior:
- Detiene y elimina todos los contenedores anteriores (`down -v`)
- Compila el proyecto con Maven dentro del contenedor
- Levanta MongoDB y la aplicación Spring Boot
- Espera a que MongoDB esté listo antes de iniciar la app (gracias al healthcheck)

La API estará disponible en `http://localhost:8080` y el frontend se cargará automáticamente.

Para detener los contenedores sin eliminar datos:
```bash
docker compose down
```

Para ver los logs en tiempo real:
```bash
docker logs franquicias-api -f
```

### Opción 2: Ejecución Local sin Docker

Si prefieres ejecutar todo en tu máquina:

1. **Instala MongoDB localmente** en el puerto 27017:
   ```bash
   # En Windows con Chocolatey
   choco install mongodb
   
   # O descarga desde: https://www.mongodb.com/try/download/community
   ```

2. **Inicia MongoDB:**
   ```bash
   mongod
   ```

3. **Compila y ejecuta la aplicación:**
   ```bash
   mvn spring-boot:run
   ```

La aplicación se levantará en `http://localhost:8080`.

## Uso de la API

### Acceder al Frontend

Simplemente abre en tu navegador:
```
http://localhost:8080
```

Verás una tabla que muestra todas las franquicias registradas en la base de datos. Si no hay datos, mostrará "No hay franquicias registradas".

### Crear Datos

Para que el frontend muestre datos, necesitas crear franquicias primero. Usa el script de PowerShell incluido:

```powershell
.\crear_franquicias_test.ps1
```

Este script crea automáticamente:
- 3 franquicias de ejemplo (McDonald's, Subway, Pizza Hut)
- 1 sucursal en la primera franquicia
- Verifica que se crearon correctamente

Luego actualiza el navegador para ver los datos en la tabla.

## Pruebas en Postman

A continuación se explica cómo probar cada endpoint. Copia exactamente lo que ves aquí.

### 1. Listar Todas las Franquicias

```
GET http://localhost:8080/franquicias
```

**Sin headers ni body necesarios**

Respuesta esperada (200 OK):
```json
[
  {
    "id": "uuid-aqui",
    "nombre": "McDonald's",
    "sucursales": [
      {
        "id": "uuid-aqui",
        "nombre": "Sucursal Centro",
        "productos": [
          {
            "id": "uuid-aqui",
            "nombre": "Hamburguesa",
            "stock": 50
          }
        ]
      }
    ]
  }
]
```

### 2. Crear una Franquicia

```
POST http://localhost:8080/franquicias
Content-Type: application/json
```

Body:
```json
{
  "nombre": "KFC"
}
```

Respuesta (201 Created):
```json
{
  "id": "f12a34b5-6789-1234-5678-9abc1def2345",
  "nombre": "KFC"
}
```

**Guarda el ID** - lo necesitarás para el siguiente paso.

### 3. Agregar una Sucursal

Usa el ID de franquicia del paso anterior:

```
POST http://localhost:8080/franquicias/f12a34b5-6789-1234-5678-9abc1def2345/sucursales
Content-Type: application/json
```

Body:
```json
{
  "nombre": "Sucursal Norte"
}
```

Respuesta (201 Created):
```json
{
  "id": "a98b7c6d-5ef4-3210-1a2b-3c4d5e6f7a8b",
  "nombre": "Sucursal Norte"
}
```

**Guarda este ID** también.

### 4. Agregar un Producto

Usa el ID de sucursal del paso anterior:

```
POST http://localhost:8080/sucursales/a98b7c6d-5ef4-3210-1a2b-3c4d5e6f7a8b/productos
Content-Type: application/json
```

Body:
```json
{
  "nombre": "Pollo Frito",
  "stock": 30
}
```

Respuesta (201 Created):
```json
{
  "id": "9z8y7x6w-5v4u-3t2s-1r0q-ponmlkjihgfe",
  "nombre": "Pollo Frito",
  "stock": 30
}
```

**Guarda este ID**.

### 5. Actualizar Stock de Producto

Usa el ID del producto del paso anterior:

```
PATCH http://localhost:8080/productos/9z8y7x6w-5v4u-3t2s-1r0q-ponmlkjihgfe/stock
Content-Type: application/json
```

Body:
```json
{
  "stock": 100
}
```

Respuesta (200 OK):
```json
{
  "header": {
    "responseCode": 200,
    "responseMessage": "Stock actualizado correctamente"
  },
  "body": null
}
```

### 6. Actualizar Nombre de Producto

```
PATCH http://localhost:8080/productos/9z8y7x6w-5v4u-3t2s-1r0q-ponmlkjihgfe/nombre
Content-Type: application/json
```

Body:
```json
{
  "nombre": "Pollo Frito Crispy"
}
```

Respuesta (200 OK):
```json
{
  "header": {
    "responseCode": 200,
    "responseMessage": "Nombre de producto actualizado correctamente"
  },
  "body": null
}
```

### 7. Actualizar Nombre de Sucursal

```
PATCH http://localhost:8080/sucursales/a98b7c6d-5ef4-3210-1a2b-3c4d5e6f7a8b/nombre
Content-Type: application/json
```

Body:
```json
{
  "nombre": "Sucursal Premium"
}
```

Respuesta (200 OK) con la misma estructura `header/body`.

### 8. Actualizar Nombre de Franquicia

```
PATCH http://localhost:8080/franquicias/f12a34b5-6789-1234-5678-9abc1def2345/nombre
Content-Type: application/json
```

Body:
```json
{
  "nombre": "KFC Americas"
}
```

Respuesta (200 OK) con la misma estructura `header/body`.

### 9. Obtener Productos con Mayor Stock

Usa el ID de la franquicia:

```
GET http://localhost:8080/franquicias/f12a34b5-6789-1234-5678-9abc1def2345/productos-mas-stock
```

Respuesta (200 OK):
```json
[
  {
    "sucursal": "Sucursal Premium",
    "producto": "Pollo Frito Crispy",
    "stock": 100
  }
]
```

### 10. Eliminar un Producto

Usa el ID del producto:

```
DELETE http://localhost:8080/productos/9z8y7x6w-5v4u-3t2s-1r0q-ponmlkjihgfe
```

Sin headers ni body.

Respuesta (200 OK) con la misma estructura `header/body`.

## Códigos de Respuesta HTTP

Cuando hagas pruebas en Postman, verás estos códigos:

- **201 Created:** El recurso fue creado exitosamente (POST de franquicia, sucursal, producto)
- **200 OK:** La operación se completó correctamente. Las actualizaciones y eliminaciones devuelven un objeto `header/body`, con `body: null`
- **200 OK:** Consulta exitosa (GET de franquicias o productos con mayor stock)
- **400 Bad Request:** Los datos enviados son inválidos (nombre vacío, stock negativo, etc.)
- **404 Not Found:** El recurso no existe (ID incorrecto o que no está en la BD)
- **500 Internal Server Error:** Error en el servidor (esto ya fue corregido)

## Estructura del Proyecto

```
.
├── src/
│   ├── main/
│   │   ├── java/com/example/franquicias/
│   │   │   ├── controller/          # Endpoints REST
│   │   │   ├── service/              # Lógica de negocio
│   │   │   ├── repository/           # Acceso a datos MongoDB
│   │   │   ├── model/                # Entidades (Franquicia, Sucursal, Producto)
│   │   │   ├── dto/                  # DTOs de request/response
│   │   │   └── exception/            # Manejo de excepciones
│   │   └── resources/
│   │       ├── application.yml       # Configuración de Spring
│   │       └── static/index.html     # Frontend
│   └── test/                         # Pruebas unitarias
├── pom.xml                           # Dependencias Maven
├── Dockerfile                        # Imagen Docker
├── docker-compose.yml                # Orquestación de contenedores
└── README.md                         # Este archivo
```

## Detalles Técnicos

### Modelo de Datos

Las entidades están anidadas en MongoDB:
- Una **Franquicia** contiene una lista de **Sucursales**
- Una **Sucursal** contiene una lista de **Productos**
- Un **Producto** tiene id, nombre y stock

Esto significa que el documento de una franquicia en MongoDB se ve así:

```json
{
  "_id": "...",
  "nombre": "McDonald's",
  "sucursales": [
    {
      "id": "...",
      "nombre": "Centro",
      "productos": [
        {
          "id": "...",
          "nombre": "Hamburguesa",
          "stock": 50
        }
      ]
    }
  ]
}
```

### Validaciones

La API valida automáticamente:
- **Nombre obligatorio:** No puedes crear un recurso sin nombre
- **Stock no negativo:** El stock siempre debe ser >= 0
- **Recursos únicos:** Cada ID es un UUID único generado automáticamente

### Logging

Todos los endpoints registran su actividad. Para verla:

En Docker:
```bash
docker logs franquicias-api -f
```

Verás líneas como:
```
[GET /franquicias] Recibida solicitud para listar todas las franquicias
[GET /franquicias] Encontradas 3 franquicias
[GET /franquicias] Consulta completada
```

En el frontend (navegador F12 → Console):
```
[INFO] Iniciando carga de franquicias...
[DEBUG] Realizando fetch a: /franquicias
[DEBUG] Respuesta recibida. Status: 200 Status Text: OK
[DEBUG] Datos parseados. Cantidad: 3
```

## Problemas Comunes y Soluciones

**La tabla del frontend está vacía**
- Asegúrate de que Docker está corriendo
- Abre la consola del navegador (F12 → Console) y busca errores
- Verifica que puedas hacer un GET a `http://localhost:8080/franquicias` desde Postman

**Error 404 al actualizar o eliminar**
- Comprueba que el ID existe: haz un GET a `/franquicias` primero
- Copia exactamente el ID de la respuesta JSON
- No uses IDs de ejemplo, deben ser reales

**Error 500 en el servidor**
- Revisa los logs: `docker logs franquicias-api`
- Asegúrate de que MongoDB está corriendo
- Reinicia los contenedores: `docker compose down -v && docker compose up --build`

**MongoDB no conecta**
- Si usas Docker, verifica que el contenedor de MongoDB está levantado: `docker ps`
- Si ejecutas localmente, abre una terminal aparte y corre `mongod`
- El puerto debe ser 27017 (por defecto)

##  Mejoras Realizadas

Durante el desarrollo se hicieron varios ajustes:

1. **Controlador mejorado:** Se agregó CORS para aceptar peticiones desde cualquier origen y logging detallado en cada operación


3. **MongoDB con healthcheck:** Docker espera a que MongoDB esté listo antes de iniciar la aplicación


5. **Manejo de errores:** La API devuelve mensajes claros cuando algo falla
