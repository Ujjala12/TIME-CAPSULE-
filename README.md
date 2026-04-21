# ⏳ Time Capsule Message App

A full-stack **Time Capsule** web application built entirely with **Java 17** and **Spring Boot 3**. Write a message, seal it with a future date, and it stays locked until that day arrives.

> **Zero external dependencies** — no Node.js, npm, React, or JavaScript frameworks. Pure Java + Thymeleaf + CSS.

---

## 🛠 Tech Stack

| Layer       | Technology                        |
|-------------|-----------------------------------|
| Language    | Java 17 LTS                       |
| Framework   | Spring Boot 3.2.5                 |
| Web         | Spring MVC                        |
| View        | Thymeleaf (server-side HTML)      |
| ORM         | Spring Data JPA + Hibernate       |
| Database    | H2 (in-memory)                    |
| Scheduler   | Spring `@Scheduled`               |
| Build       | Maven                             |
| Server      | Embedded Tomcat                   |
| Testing     | JUnit 5 + Mockito + MockMvc       |

---

## 🚀 Quick Start

### Prerequisites
- **Java 17** or later installed (`java -version`)
- **Maven 3.8+** installed (`mvn -version`)

### Run the Application
```bash
# Clone / navigate to the project directory
cd JAVA\ FULLSTACK

# Build and run in one command
mvn spring-boot:run
```

The app starts on **http://localhost:9090**

### Access Points
| URL                    | Description                  |
|------------------------|------------------------------|
| http://localhost:9090   | Compose a new capsule        |
| http://localhost:9090/capsules | View all capsules     |
| http://localhost:9090/h2-console | H2 Database Console  |

> **H2 Console**: JDBC URL = `jdbc:h2:mem:timecapsuledb`, Username = `sa`, Password = *(empty)*

---

## 📡 REST API

### Create a Capsule
```bash
curl -X POST http://localhost:9090/api/capsules \
  -H "Content-Type: application/json" \
  -d '{
    "author": "Alice",
    "message": "Hello from the past! Hope you are doing well.",
    "unlockDate": "2026-12-25"
  }'
```

### List All Capsules
```bash
curl http://localhost:8080/api/capsules
```
> 🔒 Locked capsules will have their message replaced with a placeholder.

### Get a Single Capsule
```bash
curl http://localhost:9090/api/capsules/1
```

---

## 📁 Project Structure

```
src/main/java/com/timecapsule/
├── TimeCapsuleApplication.java      # Main entry point + @EnableScheduling
├── model/
│   └── Capsule.java                 # JPA entity with validation
├── repository/
│   └── CapsuleRepository.java       # Spring Data JPA interface
├── service/
│   └── CapsuleService.java          # Business logic + message redaction
├── scheduler/
│   └── CapsuleScheduler.java        # Hourly unlock checker
└── controller/
    └── CapsuleController.java       # Web routes + REST API

src/main/resources/
├── templates/
│   ├── index.html                   # Compose form (Thymeleaf)
│   └── capsules.html                # Capsules list (Thymeleaf)
├── static/css/
│   └── style.css                    # Custom design system
└── application.properties           # H2 + JPA config

src/test/java/com/timecapsule/
├── TimeCapsuleApplicationTests.java # Context smoke test
├── service/
│   └── CapsuleServiceTest.java      # 11 unit tests (Mockito)
└── controller/
    └── CapsuleControllerTest.java   # 7 integration tests (MockMvc)
```

---

## 🧪 Running Tests

```bash
# Run all tests
mvn test

# Run with verbose output
mvn test -Dspring-boot.test.verbose=true
```

---

## 🎨 Design

- **Font**: Inter (Google Fonts)
- **Layout**: Centered single-column, max 640px
- **Colors**: Sage green accent, amber for locked, green for unlocked
- **Animations**: Card entry, lock wiggle, glow pulse, hover lifts
- **Responsive**: Mobile-first breakpoint at 640px

---

## 🔒 How Lock/Unlock Works

1. When you create a capsule, you pick a **future unlock date**
2. The message is stored but **never shown** until that date
3. A Spring `@Scheduled` task checks every hour for newly unlocked capsules
4. The API **redacts** locked messages — they can't be read even via REST

---

## 📜 License

This project is for educational/demo purposes. MIT License.
