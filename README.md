# Task Manager - Mini-projet DevSecOps

Application Web de gestion des taches (Spring Boot 3 / Java 17 / Maven).

## Prerequis
- JDK 17
- Maven 3.9+

## Lancer en local
```bash
mvn clean test          # compile + tests unitaires
mvn spring-boot:run     # demarre l'application
```
Interface web : http://localhost:8080

## API REST
| Methode | URL | Description |
|---|---|---|
| GET | /api/tasks | Liste des taches |
| GET | /api/tasks/{id} | Une tache |
| POST | /api/tasks | Creer une tache |
| PUT | /api/tasks/{id} | Modifier une tache |
| PATCH | /api/tasks/{id}/toggle | Terminer / rouvrir |
| DELETE | /api/tasks/{id} | Supprimer |

Exemple :
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Ma tache","description":"Ma description"}'
```

## Sante (probes Kubernetes)
- /actuator/health/liveness
- /actuator/health/readiness

## Build du JAR
```bash
mvn clean package
java -jar target/task-manager-1.0.0.jar
```
