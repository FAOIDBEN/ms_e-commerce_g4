# Microservice E-commerce - Système de Paiement 💳

[![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java)](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen?style=flat-square&logo=spring-boot)](https://spring.io/projects/spring-boot)
[![GraphQL](https://img.shields.io/badge/API-GraphQL-e10098?style=flat-square&logo=graphql)](https://graphql.org/)

## 📋 Présentation du Projet

Ce microservice est un **orchestrateur de paiements** développé dans le cadre du **Master 2 Génie Logiciel (Groupe 4)** au Groupe ISI (2024-2025). Il sert de pont sécurisé entre les interfaces clientes et le moteur de transactions financier.

### Rôle dans l'Écosystème
Le service agit comme intermédiaire entre :
1. **Applications clientes** : Frontend Web, Mobile.
2. **Trx-engine** : Moteur de transactions gérant les comptes bancaires (simulé).

---

## ⚙️ Fonctionnement Technique

### Architecture de Flux
`[Client App]` → `[API GraphQL]` → `[Paiement Service]` → `[Trx-engine]` → `[Réponse]`

### Flux Transactionnel
* **Réception** : Requête GraphQL entrante.
* **Validation** : Vérification des formats (téléphone, montants).
* **Vérification** : Appel au `Trx-engine` pour vérifier la validité des comptes.
* **Exécution** : Ordre de transfert financier.
* **Confirmation** : Retour du résultat avec un ID de transaction unique.

---

## 🛠️ Configuration et Prérequis

### 1. Environnement de Développement
* **JDK 17** (Obligatoire) : Vérifiez avec `java -version`.
* **Maven 3.8+** : Pour la gestion des dépendances.
* **IDE recommandé** : IntelliJ IDEA, VS Code ou Eclipse.

### 2. Dépendances Externes
Ce service dépend impérativement du **Trx-engine** :
* **URL** : `http://localhost:8089`
* **Health Check** : Vérifiez que `http://localhost:8089/actuator/health` répond `UP`.

### 3. Variables d'Environnement
```env
JAVA_HOME=/chemin/vers/jdk-17
TRX_ENGINE_URL=http://localhost:8089
SERVER_PORT=8082
