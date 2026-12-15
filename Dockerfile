# Versão online: telas e API no mesmo contêiner. No PC, o docker-compose.yml usa os Dockerfiles de cada pasta.
FROM node:24-alpine AS telas
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend .
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS api
WORKDIR /app
COPY backend/pom.xml .
COPY backend/src src
COPY --from=telas /app/dist src/main/resources/static
# Baixa as dependências e compila. Tenta duas vezes, porque um download pode falhar por instabilidade da rede.
RUN mvn -B -ntp package -DskipTests || mvn -B -ntp package -DskipTests
RUN java -Djarmode=tools -jar target/financas-api.jar extract --destination /pronto

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=api /pronto .
# Ensaia a inicialização sem banco e guarda as classes já processadas, para ligar mais rápido.
# É só otimização: se o ensaio falhar, o app inicia normalmente sem o arquivo.
RUN JWT_SECRET=somente-para-o-ensaio-da-inicializacao java -XX:ArchiveClassesAtExit=app.jsa -XX:+UseSerialGC \
      -Dspring.context.exit=onRefresh -Dspring.flyway.enabled=false -Dspring.jpa.hibernate.ddl-auto=none \
      -Dspring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect \
      -Dspring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
      -jar financas-api.jar > /dev/null 2>&1 || true
RUN adduser -D app
USER app
ENV SPRING_PROFILES_ACTIVE=online
EXPOSE 8080
ENTRYPOINT ["java", "-XX:SharedArchiveFile=app.jsa", "-Xshare:auto", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-XX:MaxRAMPercentage=45", "-Xss512k", "-jar", "financas-api.jar"]
