Microservicio de Tipo de Cambio con QuarkusEste proyecto implementa un microservicio en Quarkus para consultar el tipo de cambio del día, con una gestión del límite de consultas por cliente (DNI) y registro en una base de datos PostgreSQL.🚀 CaracterísticasConsulta de Tipo de Cambio: Consumo de una API externa (free.e-api.net.pe/tipo-cambio/today.json) para obtener el tipo de cambio actual.Gestión de Consultas por DNI: Límite de 10 consultas por DNI al día.Persistencia de Datos: Registro de cada consulta de tipo de cambio en una base de datos PostgreSQL usando Hibernate ORM con Panache.Tecnologías: JDK 21, Quarkus, Panache, RESTEasy Reactive (Jackson), REST Client Reactive (Jackson).🛠️ RequisitosPara construir y ejecutar este proyecto, necesitarás:JDK 21 o superiorApache Maven 3.8.x o superiorDocker y Docker Compose (para la configuración con PostgreSQL)Un servidor PostgreSQL (si lo ejecutas localmente sin Docker Compose)📦 Estructura del Proyecto.
├── pom.xml
├── src
│   └── main
│       ├── java
│       │   └── org
│       │       └── acme
│       │               ├── client
│       │               │   ├── ExchangeRateClient.java
│       │               │   └── ExchangeRateApiResponse.java
│       │               ├── model
│       │               │   └── ExchangeRateConsultation.java
│       │               ├── resource
│       │               │   └── ExchangeRateResource.java
│       │               └── service
│       │                   └── ExchangeRateService.java
│       └── resources
│           └── application.properties
├── Dockerfile
└── docker-compose.yml
⚙️ Configuraciónpom.xmlAsegúrate de que tu pom.xml incluya las siguientes dependencias clave para Quarkus, Panache, REST Client y PostgreSQL:<!-- ... (otras configuraciones) ... -->
<dependencies>
<dependency>
<groupId>io.quarkus</groupId>
<artifactId>quarkus-resteasy-reactive-jackson</artifactId>
</dependency>
<dependency>
<groupId>io.quarkus</groupId>
<artifactId>quarkus-rest-client-reactive-jackson</artifactId>
</dependency>
<dependency>
<groupId>io.quarkus</groupId>
<artifactId>quarkus-hibernate-orm-panache</artifactId>
</dependency>
<dependency>
<groupId>io.quarkus</groupId>
<artifactId>quarkus-jdbc-postgresql</artifactId>
</dependency>
  <!-- ... (otras dependencias) ... -->
</dependencies>
<!-- ... (resto del pom.xml) ... -->
src/main/resources/application.propertiesConfigura la conexión a tu base de datos PostgreSQL y la URL del cliente REST.Para ejecución local (sin Docker Compose):quarkus.datasource.db-kind=postgresql
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/exchange_rate_db
quarkus.datasource.jdbc.driver=org.postgresql.Driver
quarkus.datasource.username=your_pg_user # Cambia esto por tu usuario de PostgreSQL
quarkus.datasource.password=your_pg_password # Cambia esto por tu contraseña de PostgreSQL

# Configuración de Hibernate ORM (creará/actualizará el esquema automáticamente)
quarkus.hibernate-orm.database.generation=drop-and-create # Ojo: Esto borra y recrea la BD en cada inicio. Usar 'update' para producción.
quarkus.hibernate-orm.log.sql=true

# URL para la API externa de tipo de cambio
quarkus.rest-client."org.acme.exchange.client.ExchangeRateClient".url=https://free.e-api.net.pe
Para ejecución con Docker Compose (recomendado):Ajusta la URL de la base de datos, el usuario y la contraseña para que coincidan con tu docker-compose.yml.quarkus.datasource.db-kind=postgresql
quarkus.datasource.jdbc.url=jdbc:postgresql://postgres:5432/tipo_cambio_db # 'postgres' es el nombre del servicio en docker-compose
quarkus.datasource.jdbc.driver=org.postgresql.Driver
quarkus.datasource.username=abc_user # Usuario definido en docker-compose.yml
quarkus.datasource.password=abc_password # Contraseña definida en docker-compose.yml

# Configuración de Hibernate ORM
quarkus.hibernate-orm.database.generation=drop-and-create
quarkus.hibernate-orm.log.sql=true

# URL para la API externa de tipo de cambio
quarkus.rest-client."org.acme.exchange.client.ExchangeRateClient".url=https://free.e-api.net.pe

# Opcional: Cambiar el puerto HTTP de Quarkus
# quarkus.http.port=8081
🏃 Ejecución Local (sin Docker Compose)Asegúrate de tener un servidor PostgreSQL en ejecución en localhost:5432 con una base de datos llamada exchange_rate_db (o el nombre que hayas configurado) y las credenciales correctas.Navega a la raíz del proyecto en tu terminal.Ejecuta la aplicación en modo desarrollo (con recarga en caliente):mvn quarkus:dev
La aplicación se iniciará en http://localhost:8080 (o el puerto que hayas configurado en application.properties).🐳 Ejecución con Docker ComposeEsta es la forma recomendada para ejecutar la aplicación junto con su base de datos PostgreSQL en un entorno aislado.Crea un Dockerfile en la raíz de tu proyecto Quarkus (si aún no lo tienes). Aquí un ejemplo:# Dockerfile para la aplicación Quarkus
FROM quay.io/quarkus/ubi-quarkus-mandrel-builder-image:jdk-21 AS build
WORKDIR /home/quarkus
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src
RUN ./mvnw -B clean package -DskipTests

FROM quay.io/quarkus/ubi-quarkus-mandrel-image:jdk-21
WORKDIR /app
COPY --from=build /home/quarkus/target/quarkus-app/lib/ /app/lib/
COPY --from=build /home/quarkus/target/quarkus-app/*.jar /app/
COPY --from=build /home/quarkus/target/quarkus-app/app/ /app/app/
COPY --from=build /home/quarkus/target/quarkus-app/quarkus/ /app/quarkus/

EXPOSE 8080
CMD ["java", "-jar", "quarkus-run.jar"]
Crea o actualiza tu docker-compose.yml:services:
postgres:
image: postgres:16
container_name: quarkus_postgres
environment:
POSTGRES_USER: abc_user
POSTGRES_PASSWORD: abc_password
POSTGRES_DB: tipo_cambio_db
ports:
- "5432:5432"
volumes:
- pgdata:/var/lib/postgresql/data
networks:
- quarkus-net

quarkus_app:
build: . # Construye la imagen desde el Dockerfile en el directorio actual
container_name: exchange_rate_app
ports:
- "8080:8080" # Mapea el puerto del host al puerto del contenedor Quarkus
environment:
# Estas variables de entorno sobreescriben las de application.properties
QUARKUS_DATASOURCE_JDBC_URL: jdbc:postgresql://postgres:5432/tipo_cambio_db
QUARKUS_DATASOURCE_USERNAME: abc_user
QUARKUS_DATASOURCE_PASSWORD: abc_password
depends_on:
- postgres # Asegura que Postgres se inicie antes que Quarkus
networks:
- quarkus-net

volumes:
pgdata:

networks:
quarkus-net:
Inicia los servicios con Docker Compose:Navega a la carpeta donde se encuentra tu docker-compose.yml y ejecuta:docker-compose up --build
Esto construirá la imagen de tu aplicación Quarkus (si no existe o ha cambiado) e iniciará ambos contenedores.✅ Pruebas (Usando curl)Una vez que la aplicación esté en ejecución (ya sea localmente o con Docker Compose), puedes probar el endpoint.El endpoint para la consulta es: GET /exchange-rate?dni={your_dni_number}Reemplaza {your_dni_number} con cualquier cadena que represente un DNI, por ejemplo, 12345678.# Primera consulta para el DNI 12345678
# Debería retornar el tipo de cambio y registrar la consulta
curl "http://localhost:8080/exchange-rate?dni=12345678"
```bash
# Consultas repetidas para el mismo DNI hasta el límite de 10
# Las primeras 9 veces (después de la primera), deberías obtener el tipo de cambio
for i in $(seq 1 9); do curl "http://localhost:8080/exchange-rate?dni=12345678"; done
```bash
# La onceava consulta (después de las 10 permitidas)
# Debería retornar un error 429 Too Many Requests
curl "http://localhost:8080/exchange-rate?dni=12345678"
```bash
# Consulta para un DNI diferente (debería funcionar)
curl "http://localhost:8080/exchange-rate?dni=87654321"
🛑 Detener la AplicaciónSi usas mvn quarkus:dev: Presiona Ctrl+C en tu terminal.Si usas Docker Compose: En la terminal donde ejecutaste docker-compose up, presiona Ctrl+C. Para detener y eliminar los contenedores y redes (pero conservar los volúmenes de datos), ejecuta:docker-compose down
Si quieres eliminar también los volúmenes de datos (reiniciar la base de datos completamente), usa:docker-compose down -v
