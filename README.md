# MCS - Malian Constitution Simplified

Assistant IA intelligent pour répondre aux questions sur la Constitution du Mali en utilisant la technologie RAG (Retrieval-Augmented Generation).

## 📋 Description

Ce projet est une application Spring Boot qui utilise l'IA pour simplifier l'accès à la Constitution malienne. Il combine :
- **Spring AI** pour l'intégration avec OpenAI GPT-4
- **PGVector** pour le stockage vectoriel des documents
- **RAG (Retrieval-Augmented Generation)** pour des réponses précises basées sur le contenu réel de la Constitution

## 🚀 Fonctionnalités

- ✅ Chargement automatique de la Constitution malienne (PDF) dans une base vectorielle
- ✅ Recherche sémantique dans le document
- ✅ Réponses en français basées uniquement sur le contenu de la Constitution
- ✅ Citations des articles pertinents
- ✅ API REST simple pour poser des questions

## 🛠️ Technologies utilisées

- **Java** (Spring Boot 3.5.8)
- **Spring AI** (1.1.0)
- **OpenAI GPT-4**
- **PostgreSQL** avec extension **pgvector**
- **Docker Compose** pour la base de données
- **Maven** pour la gestion des dépendances

## 📦 Prérequis

- Java 17 ou supérieur
- Docker Desktop
- Maven
- Une clé API OpenAI

## ⚙️ Configuration

### 1. Clé API OpenAI

Définissez votre clé API OpenAI comme variable d'environnement :

```bash
# Windows (PowerShell)
$env:OPENAI_API_KEY="votre-clé-api-openai"

# Linux/Mac
export OPENAI_API_KEY="votre-clé-api-openai"
```

### 2. Base de données PostgreSQL

Le projet utilise Docker Compose pour gérer PostgreSQL avec pgvector. La configuration se trouve dans `compose.yaml` :

```yaml
services:
  pgvector:
    image: 'pgvector/pgvector:pg16'
    environment:
      - 'POSTGRES_DB=mcs'
      - 'POSTGRES_PASSWORD=postgres'
      - 'POSTGRES_USER=postgres'
    ports:
      - '5432'
```

Spring Boot Docker Compose démarrera automatiquement le conteneur au lancement de l'application.

### 3. Configuration de l'application

Le fichier `application.yaml` contient la configuration :

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/mcs
    username: postgres
    password: postgres
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: gpt-4
          temperature: 0.1
          max-tokens: 1000
```

## 🚀 Démarrage

### Option 1 : Avec Maven

```bash
# Cloner le projet
cd mcs

# Compiler et lancer
./mvnw spring-boot:run
```

### Option 2 : Avec votre IDE

1. Ouvrez le projet dans votre IDE (IntelliJ IDEA, Eclipse, VS Code)
2. Assurez-vous que Docker Desktop est démarré
3. Exécutez la classe `McsApplication.java`

### Premier démarrage

Au premier lancement, l'application va :
1. Démarrer PostgreSQL avec pgvector via Docker Compose
2. Créer les extensions et tables nécessaires
3. Charger le PDF de la Constitution malienne dans le vector store
4. Afficher : `"Application is ready to Serve the Requests"`

⏱️ Le chargement initial peut prendre quelques minutes.

## 📖 Utilisation

### API REST

L'application expose un endpoint GET à la racine :

```bash
# Question par défaut
curl http://localhost:8080/

# Question personnalisée
curl "http://localhost:8080/?question=Quels sont les pouvoirs du président?"
```

### Exemples de questions

- "Quels sont les pouvoirs du président de la République?"
- "Comment est élu le président?"
- "Quelle est la durée du mandat présidentiel?"
- "Quels sont les droits fondamentaux des citoyens?"
- "Comment fonctionne l'Assemblée nationale?"

### Réponse

L'API retourne une réponse en texte brut générée par GPT-4, basée uniquement sur les documents pertinents trouvés dans la Constitution.

## 📁 Structure du projet

```
mcs/
├── src/
│   ├── main/
│   │   ├── java/com/kitc/mcs/
│   │   │   ├── McsApplication.java      # Point d'entrée
│   │   │   ├── MCSController.java       # API REST
│   │   │   └── DataLoader.java          # Chargement du PDF
│   │   └── resources/
│   │       ├── application.yaml         # Configuration
│   │       ├── schema.sql              # Schéma de la base
│   │       └── mali-constitution.pdf   # Document source
├── compose.yaml                         # Docker Compose
├── pom.xml                             # Dépendances Maven
└── README.md
```

## 🔧 Dépannage

### Erreur de connexion à la base de données

Si vous obtenez `password authentication failed for user "postgres"` :

1. Arrêtez tous les conteneurs PostgreSQL existants dans Docker Desktop
2. Supprimez les volumes associés
3. Relancez l'application

### Le vector store est vide

Si le compteur affiche 0 enregistrements mais ne charge pas :

1. Vérifiez que le fichier `mali-constitution.pdf` existe dans `src/main/resources/`
2. Vérifiez les logs pour des erreurs de lecture du PDF
3. Supprimez la table `vector_store` et relancez

```sql
DROP TABLE IF EXISTS vector_store;
```

### Erreur OpenAI API

Vérifiez que :
- Votre clé API est valide
- La variable d'environnement `OPENAI_API_KEY` est définie
- Vous avez des crédits disponibles sur votre compte OpenAI

## 🧪 Architecture RAG

Le système utilise l'architecture RAG (Retrieval-Augmented Generation) :

1. **Indexation** : Le PDF est découpé en chunks et transformé en embeddings (vecteurs 1536 dimensions)
2. **Stockage** : Les embeddings sont stockés dans PostgreSQL avec pgvector
3. **Recherche** : Pour chaque question, on trouve les 10 documents les plus similaires (seuil 0.5)
4. **Génération** : GPT-4 génère une réponse basée uniquement sur ces documents

## 📝 Licence

Ce projet est à usage éducatif et de recherche.

## 👥 Auteur

KITC - Malian Constitution Simplified

## 🤝 Contribution

Les contributions sont les bienvenues ! N'hésitez pas à ouvrir une issue ou une pull request.
