# College AI Help Desk
Java 17, Spring Boot, MySQL (H2 for quick start), REST APIs, JWT, LLM API.

## Run
Needs JDK 17+ and Maven: `mvn spring-boot:run`, then open http://localhost:8080

## MySQL
Set DB_PASSWORD, then: `mvn spring-boot:run -Dspring-boot.run.profiles=mysql`

## AI answers
Set LLM_API_KEY and LLM_MODEL (from your provider). LLM_URL defaults to Gemini's OpenAI-compatible endpoint.
Without them, tickets are saved with a standard reply.
