# Gestion des projets - Backend

Backend Spring Boot (Java 17, Maven, MySQL) avec un pipeline CI/CD Jenkins.

## Pipeline (Jenkinsfile)

```
Git -> Jenkins -> Build & Test Maven -> Docker Build -> Docker Push
    -> Deploiement MySQL -> Deploiement backend-app -> Verification (docker ps, docker logs)
```

| Etape | Commande principale |
|---|---|
| Build & Test Maven | `mvn clean package` |
| Docker Build | `docker build -t backend-app:latest .` |
| Docker Push | `docker login localhost:5000` puis `docker tag` / `docker push localhost:5000/backend-app:latest` |
| Deploiement MySQL | `docker run -d --name mysql --network devops-net ... mysql:8.0` |
| Deploiement backend-app | `docker stop/rm backend-app`, `docker pull`, `docker run -d --name backend-app -p 8089:8080 ...` |
| Verification | `docker ps`, `docker logs backend-app` |

## Prerequis

- Registre Docker prive sur `localhost:5000` (image `registry:2` avec authentification htpasswd).
- Credential Jenkins de type *Username with password* avec l'ID `registry-creds`.
- L'utilisateur `jenkins` est membre du groupe `docker`.

## Acces

- API : http://localhost:8089/projet/all
- Les tests Maven utilisent une base H2 en memoire (`src/test/resources/application.properties`),
  ils n'ont donc pas besoin de MySQL.
