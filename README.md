# ProcureFlow – Purchase Request & Approval Management System

A business-oriented procurement management application built using **Java, Spring Boot, Vaadin Flow, Spring Data JPA, Hibernate, and MySQL**.

## Overview

ProcureFlow simplifies organizational procurement by providing a centralized platform for employees to submit purchase requests and managers to review, approve, or reject them.

## Key Features

- Purchase request creation and management
- Interactive Vaadin Grid with search and filtering
- Form binding and validation using Vaadin Binder
- Manager approval and rejection workflow
- Approval comments and timestamps
- Procurement dashboard with expenditure metrics
- MySQL persistence using Spring Data JPA
- Business rule enforcement in the service layer

## Technology Stack

- Java 21
- Spring Boot 3.5
- Vaadin Flow 24
- Spring Data JPA
- Hibernate
- MySQL 8
- Maven

## Architecture

Layered architecture consisting of:
1. Presentation Layer – Vaadin Flow
2. Business Layer – Spring Services
3. Persistence Layer – Spring Data JPA
4. Database Layer – MySQL

## Running Locally

1. Install JDK 21, Maven, and MySQL.
2. Create the `procureflow` database.
3. Configure MySQL credentials as environment variables DB_USERNAME and DB_PASSWORD.
4. Run `mvn clean install`.
5. Start using `mvn spring-boot:run`.
6. Access `http://localhost:8080`.

## Project Screenshots

<img width="827" height="212" alt="image" src="https://github.com/user-attachments/assets/87217063-25b7-4766-9695-dc65dd70bbbc" />

<img width="959" height="224" alt="image" src="https://github.com/user-attachments/assets/83dfc255-4128-4ffb-9da4-345e97eefe7e" />

<img width="955" height="440" alt="image" src="https://github.com/user-attachments/assets/c809f456-d1ba-4d29-92ca-f20d92c72cea" />


## SonarCloud Integration
Project's SonarCloud Link : https://sonarcloud.io/project/overview?id=prtkcse_vaadin-springboot-procurement-management

Project's SonarCloud Dashboard Screenshot :

<img width="859" height="471" alt="image" src="https://github.com/user-attachments/assets/dd1bcf90-efc8-4783-b3cc-9002034f83fe" />
