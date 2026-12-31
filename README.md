# Pinklie Atacado

Site de venda de roupas no atacado para Manaus.

## Stack

- Frontend: Angular 22
- Backend: Spring Boot 4.2 + Java 25
- Banco: PostgreSQL
- Migração: Flyway

## Como subir

1. PostgreSQL:

```powershell
docker compose up -d
```

2. Backend, com Java 25 e Maven Central:

```powershell
$env:JAVA_HOME = "C:\Users\claudemir\.jdks\openjdk-25.0.2"
cd backend
mvn -s maven-settings.xml spring-boot:run
```

3. Frontend:

```powershell
cd frontend
npm start
```

O catálogo fica em `http://localhost:4200`. A API fica em `http://localhost:8080`.

## Specs

As HUs estão em `specs/`. A implementação atual cobre HU-01, HU-02 e HU-03.
