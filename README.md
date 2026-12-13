# network-monitor

<p align="center">
  <strong>Local network scanner and device monitor built with Java 21, Spring Boot, and Docker support.</strong>
</p>

<p align="center">
  <a href="https://github.com/aajli-Abdallah/network-monitor/releases/tag/v1.0.0"><img src="https://img.shields.io/badge/Release-v1.0.0-indigo.svg" alt="Version 1.0.0" /></a>
  <img src="https://img.shields.io/badge/Platform-Java%2021%20%7C%20Docker-blue.svg" alt="Java 21" />
  <img src="https://img.shields.io/badge/Stack-Spring%20Boot%203.3.4%20%7C%20Spring%20Data%20JPA-blueviolet.svg" alt="Spring Boot 3.3.4" />
  <img src="https://img.shields.io/badge/Privacy-100%25%20Local%20%7C%20Zero%20Telemetry-success.svg" alt="100% Local" />
  <img src="https://img.shields.io/badge/License-MIT%20%C2%A9%202026-amber.svg" alt="MIT License" />
</p>

---

**network-monitor** is a Spring Boot 3.3.4 service for local network scanning and device monitoring. Designed as a clean, containerized Java 21 backend with Spring Data JPA and OpenAPI (`springdoc-openapi` 2.6.0), it provides local network visibility without external cloud dependencies.

---

## 📖 Table of Contents
- [Highlights & Principles](#-highlights--principles)
- [Key Features](#-key-features)
- [Design & User Experience](#-design--user-experience)
- [Privacy & Offline First](#-privacy--offline-first)
- [Technical Architecture](#-technical-architecture)
- [Documentation & Blueprint](#-documentation--blueprint)
- [Changelog & Releases](#-changelog--releases)
- [Roadmap](#-roadmap)
- [Author](#-author)

---

## 💡 Highlights & Principles

- **100% Local Execution:** Runs on your local machine or local Docker host with zero external cloud calls or telemetry.
- **Clean Spring Boot Architecture:** Built on Spring Boot 3.3.4, Spring Web, and Spring Data JPA with Java 21.
- **Container-Ready:** Includes `Dockerfile`, `.dockerignore`, and `docker-compose.yml` for reproducible local deployment.

---

## 🎯 Key Features

### 🌐 Local Network Scanning & Monitoring
- **Device Discovery:** Scans local network interfaces and tracks discovered devices.
- **Persistent Device Registry:** Stores device records via Spring Data JPA.
- **REST & OpenAPI Documentation:** Built-in API documentation via `springdoc-openapi` (`2.6.0`).

### 🐳 Containerized Deployment
- **Maven & Docker:** Run locally with `mvn spring-boot:run` or spin up via `docker-compose up --build`.

---

## 🎨 Design & User Experience

- **API-First Design:** Clean REST endpoints documented via Swagger/OpenAPI for easy integration with dashboards or scripts.

---

## 🔒 Privacy & Offline First

All scanning and device state remain strictly within your local network environment. Zero telemetry, zero external analytics, and zero cloud accounts required.

---

## 🏗️ Technical Architecture

- **Language:** Java 21
- **Framework:** Spring Boot `3.3.4` (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`)
- **API Docs:** `springdoc-openapi` `2.6.0`
- **Build & Packaging:** Maven (`com.networkmonitor:network-monitor:1.0.0`, JAR packaging)
- **Containers:** `Dockerfile` + `docker-compose.yml`

---

## 📚 Documentation & Blueprint

- [`pom.xml`](pom.xml) &ndash; Maven build configuration and dependency versions.
- [`Dockerfile`](Dockerfile) & [`docker-compose.yml`](docker-compose.yml) &ndash; Container build and runtime configuration.

---

## 📦 Changelog & Releases

Releases are available under GitHub [Releases](https://github.com/aajli-Abdallah/network-monitor/releases):
- [network-monitor v1.0.0](https://github.com/aajli-Abdallah/network-monitor/releases/tag/v1.0.0) &ndash; Initial standardized release with Spring Boot 3.3.4, Java 21, and Docker configuration.

---

## 🗺️ Roadmap

- [x] **v1.0.0:** Core Spring Boot 3.3.4 scanner service, JPA persistence, Docker setup, standardized repository config.
- [ ] **Future:** Extended alerting hooks and historical uptime metrics.

---

## 👤 Author

**AAJLI Abdallah**  
- 📧 Email: [ingenieur.aajli@gmail.com](mailto:ingenieur.aajli@gmail.com)  
- 🐙 GitHub: [@aajli-Abdallah](https://github.com/aajli-Abdallah)  
- 🌐 Website: [aajli.com](https://aajli.com)  

© 2026 AAJLI Abdallah. All rights reserved.
