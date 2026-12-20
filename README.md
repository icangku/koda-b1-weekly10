Application Overview: Deskripsi sistem Helpdesk Management System (KodaDesk) berbasis Java & Spring Boot tanpa ketergantungan database (In-Memory Repository).

Features: CRUD Category & Ticket, Unique Ticket Number, Searching/Filtering/Sorting/Pagination berbasis Java Stream API, Secure File Upload/Download (Apache Tika MIME & signature inspection, Path Traversal protection), CSV Export dengan proteksi Formula Injection, Middleware (CorrelationIdFilter, SecurityHeadersFilter, HandlerLoggingInterceptor), Spring AOP Execution Time Monitoring, Actuator Health & Metrics, dan OpenAPI/Scalar UI.

Project Structure: Pohon direktori src/main/java/koda/helpdesk/... dan src/test/java/koda/helpdesk/....

Configuration & Profiles: Penjelasan application.yml, application-dev.yml, application-prod.yml, application-test.yml, serta variabel environment (SPRING_PROFILES_ACTIVE, SERVER_PORT, UPLOAD_DIR, FRONTEND_ORIGIN).

How to Run & Test:

Menjalankan aplikasi: ./mvnw spring-boot:run

Dokumentasi API interaktif: http://localhost:8080/scalar

Menjalankan seluruh Automated Test: ./mvnw test
