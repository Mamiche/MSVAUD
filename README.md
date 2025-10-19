# 🟢 MSVAUD — Gestion des Clients et Contrats d’Assurance (Vaudoise)

## 🧩 Présentation

**MSVAUD** est une application de gestion des **clients** et **contrats d’assurance** développée pour la **Vaudoise Assurances**.
Elle centralise les données clients (personnes et entreprises) et les contrats associés, dans une architecture modulaire et évolutive.

Le projet suit une **architecture hexagonale (Ports & Adapters)** garantissant :

* Une séparation stricte entre le domaine métier et l’infrastructure,
* Une testabilité accrue,
* Une évolutivité technique (persistance, exposition, intégration).

---

## ⚙️ Stack Technique

| Composant               | Technologie                      |
| ----------------------- | -------------------------------- |
| **Framework**           | Spring Boot 3.x                  |
| **Architecture**        | Hexagonale (Ports & Adapters)    |
| **Base de données**     | PostgreSQL                       |
| **Migration de schéma** | Flyway                           |
| **ORM**                 | Spring Data JPA                  |
| **Langage**             | Java 17+                         |
| **Tests**               | JUnit 5, Mockito |
| **Build Tool**          | Maven                            |
| **API**                 | RESTful (Spring Web)             |
| **Documentation API**   | OpenAPI / Swagger                |
| **CI/CD**               | GitLab CI                        |
| **Acceptance**          | Newman                           |

---

## 🧮 Modèle de Données

Les tables `client` et `contract` sont gérées via **Flyway** et définies dans `V1__init_clients_contracts.sql`.

### Table : `client`

* `id` (UUID, PK)
* `type` (`person` / `company`)
* `name`, `phone`, `email`
* `birthdate` *(pour les personnes)*
* `company_identifier` *(pour les entreprises)*

### Table : `contract`

* `id` (UUID, PK)
* `client_id` (FK → client)
* `start_date`, `end_date`
* `cost_amount` (≥ 0)
* `update_date` (timestamp, `CURRENT_TIMESTAMP`)

![DATABASE](docs/db_schema.png )
---

## 🛠️ Installation & Configuration

### 1️⃣ Lancer PostgreSQL

#### Option Docker

```bash
docker run --name msvaud-postgres \
  -e POSTGRES_DB=postgres \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:15
```

#### Option locale

```bash
sudo service postgresql start
sudo -u postgres psql -c "CREATE DATABASE postgres;"
```

---

### 2️⃣ Configurer `application.properties`

```properties
# DATASOURCE
spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.username=postgres
spring.datasource.password=postgres

# FLYWAY
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
```

---

### 3️⃣ Appliquer les migrations Flyway (Optionel)

```bash
mvn flyway:migrate
```

---

### 4️⃣ Démarrer l’application

```bash
mvn spring-boot:run
```
![Lancement MSVAUD](docs/msvaud_lancement.png)

Application accessible sur :
👉 [http://localhost:8080](http://localhost:8080)

![Swagger MSVAUD](docs/msvaud-swagger.png)
---

## 🔍 Points d’entrée de l’API

### 🧾 Contrats

**Opérations sur les contrats**

| Méthode | Endpoint                               | Description                                                       |
| ------- | -------------------------------------- | ----------------------------------------------------------------- |
| `PUT`   | `/v1/contracts/{contractId}`           | Met à jour un contrat par son identifiant                         |
| `GET`   | `/v1/clients/{clientId}/contracts`     | Liste les contrats **actifs** d’un client                         |
| `POST`  | `/v1/clients/{clientId}/contracts`     | Crée un contrat pour un client                                    |
| `GET`   | `/v1/clients/{clientId}/contracts/sum` | Calcule la **somme des montants** des contrats actifs d’un client |

---

### 👥 Clients

**Opérations sur les clients**

| Méthode  | Endpoint                 | Description                       |
| -------- | ------------------------ | --------------------------------- |
| `GET`    | `/v1/clients/{clientId}` | Lire les informations d’un client |
| `PUT`    | `/v1/clients/{clientId}` | Mettre à jour un client           |
| `DELETE` | `/v1/clients/{clientId}` | Supprimer un client               |
| `POST`   | `/v1/clients`            | Créer un nouveau client           |

---

## 🧪 Tests

```bash
mvn test
```

Tests :

* Domain & cas d’usage,
* Persistance (Testcontainers PostgreSQL),
* Intégration REST complète.

---

## ✅ Tests d’acceptance avec Newman

Le projet dispose d’un fichier **`integration-tests-newman.json`** pour les tests d’acceptance.

### Prérequis

* Node.js installé
* Newman installé globalement :

```bash
npm install -g newman
```

### Lancer les tests

```bash
newman run integration-tests-newman.json --env-var "baseUrl=http://localhost:8080"
```

#### Options utiles

* Générer un rapport HTML :

```bash
newman run integration-tests-newman.json \
  --env-var "baseUrl=http://localhost:8080" \
  -r html,cli
```
![Test acceptance](docs/msvaud_ajout_client_errone.png )

* Ajouter un timeout global :

```bash
newman run integration-tests-newman.json --timeout-request 5000
```

---

## 🔁 Intégration Continue (CI/CD)

Le projet intègre un **pipeline GitLab CI** simple pour automatiser la construction, les tests et la création d’images Docker.

### 📄 Fichier `.gitlab-ci.yml`

```yaml
stages:
  - build
  - test
  - docker

image: maven:3.9.6-eclipse-temurin-17

cache:
  paths:
    - .m2/repository

build:
  stage: build
  script:
    - mvn clean package -DskipTests
  artifacts:
    paths:
      - target/*.jar

test:
  stage: test
  script:
    - mvn test

docker-build:
  stage: docker
  image: docker:24.0.7
  services:
    - docker:24.0.7-dind
  variables:
    DOCKER_HOST: tcp://docker:2375/
    DOCKER_TLS_CERTDIR: ""
    IMAGE_TAG: $CI_REGISTRY_IMAGE:${CI_COMMIT_REF_SLUG}-SNAPSHOT-${CI_COMMIT_SHORT_SHA}
    PROJECT_NAME: $CI_PROJECT_NAME
    VERSION: $CI_COMMIT_TAG
  script:
    - docker login -u "$CI_REGISTRY_USER" -p "$CI_REGISTRY_PASSWORD" $CI_REGISTRY
    - docker build --build-arg PROJECT_NAME=$PROJECT_NAME --build-arg VERSION=$VERSION -t $IMAGE_TAG .
    - docker push $IMAGE_TAG
  needs:
    - build
```

### ⚙️ Étapes du pipeline

| Étape      | Description                                               |
| ---------- | --------------------------------------------------------- |
| **build**  | Compile le projet et crée l’artefact `.jar`               |
| **test**   | Exécute les tests unitaires et d’intégration              |
| **docker** | Construit et publie l’image Docker sur le registre GitLab |

![pipeline MSVAUD](docs/pipeline.png)
![Image Docker MSVAUD](docs/image_docker_msvaud_generated.png)


### 🔑 Variables d’environnement utilisées

| Variable               | Description                               |
| ---------------------- | ----------------------------------------- |
| `CI_REGISTRY`          | Registre Docker GitLab                    |
| `CI_REGISTRY_USER`     | Utilisateur du registre                   |
| `CI_REGISTRY_PASSWORD` | Token d’accès au registre                 |
| `CI_PROJECT_NAME`      | Nom du projet                             |
| `CI_COMMIT_REF_SLUG`   | Branche normalisée                        |
| `CI_COMMIT_SHORT_SHA`  | Hash court du commit                      |
| `CI_COMMIT_TAG`        | Tag Git (utilisé pour versionner l’image) |

---

## 🧑‍💻 Auteurs

* Contact : `aithammou.mamiche96@gmail.com`



