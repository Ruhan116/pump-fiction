 # Pump Fiction — Short-Term Prototype PRD
 
 ## Version
 **v0.2 — Short-Term Prototype**  
 **Date:** 2025-10-30  
 **Author:** MacroHard Team  
 
 ---
 
 ## 1. Goal
 
 Build a **functional prototype** of Pump Fiction that demonstrates the core user experience:
 - Logging workouts and food
 - Viewing progress over time
 - Setting goals
 - Using an AI chatbot for guidance
 - Exploring trainers and marketplace items (without payments)
 
 This version is focused on usability and experience, **not full automation or monetization**.
 
 ---
 
 ## 2. Scope Overview
 
 ### Included in Prototype
 - Workout and exercise logging  
 - Nutrition tracking via food search dropdown (database-backed)  
 - Goal setting (weight & nutrition goals)  
 - Progress visualization (charts for weight/workouts, no forecasts)  
 - AI chatbot for guidance  
 - Trainer marketplace (browse, select/book, and chat; no payment processing) and product marketplace (view-only for end users; ADMIN can manage catalog via admin APIs)
 
 ### Excluded
 - Gamification (badges, streaks, challenges)  
 - Payment API integration  
 - Predictive AI analytics (plateau detection, forecasting)  
 - Client dashboards and trainer billing  
 - Social sharing and feed  
 
 ---
 
 ## 3. Core Functional Requirements
 
### FR1 — Authentication & RBAC
- User registration and login (email/password)
- Basic profile with name, gender, age, weight, height
- Role-based access control (RBAC) with roles: `ADMIN`, `TRAINER`, `USER`
	- `ADMIN`: manage product catalog (add/edit/remove), verify trainers, view system metrics
	- `TRAINER`: manage availability, respond to messages, confirm/cancel bookings for own schedule
	- `USER`: browse/search, create bookings, message trainers, log workouts/nutrition
 
 ### FR2 — Workout Logging
 - Add workouts with date, exercise, sets, reps, and weight
 - Edit or delete workout logs
 - Display past workouts in list or calendar view
 
 ### FR3 — Progress Visualization
 - Graph of progress over time:
	 - Workout volume trends (per week)
	 - Weight change line graph
 - Only past and current data — **no forecasts**
 
 ### FR4 — Nutrition Tracking
 - Search and select food items from dropdown (linked to nutrition database)
 - Automatically calculate calories and macros (protein, carbs, fat)
 - View daily summary of intake
 - Set and display daily nutrition/weight goals
 
 ### FR5 — AI Chatbot
 - Context-aware chatbot answering user questions on:
	 - Fitness routines
	 - Nutrition basics
	 - App navigation help
 - RAG optional (local mock knowledge base acceptable for prototype)
 - Display disclaimer for medical advice
 
 ### FR6 — Trainer Marketplace
 - Browse verified trainers (bio, specialization, rating)
 - Select and book trainers (in-app booking/scheduling flow; prototype supports requests and basic confirmations — payments are excluded)
 - In-app chat/messaging between user and trainer for communication and coaching (text-first; expand later to calls/video)
 
 ### FR7 — Product Marketplace
 - Browse products (fitness gear, apparel, supplements)
 - Search/filter supported
 - View-only (no checkout)
 
 ---
 
 ## 4. Non-Functional Requirements
 
 | ID | Requirement |
 |----|--------------|
 | **NFR1** | Cross-platform app (Flutter) for Android and iOS |
| **NFR2** | Backend with Java Spring Boot microservices + PostgreSQL (Supabase) |
 | **NFR3** | Food and trainer data stored in relational DB |
 | **NFR4** | Response time <500ms for main API endpoints |
 | **NFR5** | AI chatbot powered by OpenAI GPT-4o-mini |
 | **NFR6** | Data encrypted in transit (TLS 1.3) |
 | **NFR7** | MVP hosted on Render/Railway for backend, Supabase DB |
 | **NFR8** | Local caching (SQLite) for offline logging |
 | **NFR9** | 70% unit test coverage minimum for backend modules |
| **NFR10** | Role-based authorization enforced via JWT roles/claims (ADMIN/TRAINER/USER) |
 
 ---
 
 ## 5. UI Summary
 
 | Screen | Description |
 |---------|--------------|
 | **Onboarding** | Capture goals and metrics |
 | **Dashboard** | Quick summary: today’s workout, calorie summary, chatbot access |
 | **Workout Log** | Add/edit/view exercises |
 | **Progress View** | Graph of workout volume and weight |
 | **Nutrition Tracker** | Food search + daily macro summary |
 | **Chatbot** | Floating button access, full chat view |
 | **Trainer Marketplace** | Grid view of trainers with filters |
 | **Product Marketplace** | Grid/list view of items |
 
 ---
 
 ## 6. Technical Overview
 
 **Frontend (Flutter)**  
 - State management: Riverpod  
 - Local storage: SQLite  
 - Charts: fl_chart  
 - API client: Dio  
 
**Backend (Spring Boot microservices)**  
- Architecture: Small set of focused Spring Boot services (e.g. auth-service, user-service, workout-service, nutrition-service, chatbot-service, marketplace-service, trainer-service, booking-service). Services communicate via REST and lightweight async messaging where useful.  
- ORM / Persistence: Spring Data JPA (Hibernate) with PostgreSQL per-service schemas; services own their own schema and data models.  
- Auth & Security: Spring Security with JWT tokens (OAuth2/OIDC-compatible for future integrations).  
	- RBAC: Roles `ADMIN`, `TRAINER`, `USER` issued in JWT (roles/authorities claim); method and endpoint-level authorization.  
- Build / Tooling: Maven or Gradle, containerized with Docker; optionally orchestrated with Kubernetes for staging/prod.  
- Endpoints (service-scoped examples):
	- auth-service: `/auth/*` (register, login, token refresh)
	- user-service: `/users/*` (profile, preferences)
	- workout-service: `/workouts/*` (CRUD workout logs)
	- nutrition-service: `/nutrition/*` (food search, logs, macros)
	- chatbot-service: `/chatbot/*` (chat sessions, RAG hooks)
	- trainer-service: `/trainers/*` (browse, profile)
	- booking-service: `/trainers/book` (create booking/request, confirm, cancel)
	- marketplace-service: `/marketplace/*` (products browse, filters)
- Integration: OpenAI (chatbot-service) for LLM features; external food APIs (Open Food Facts) or internal food table synced into nutrition-service.  
- Observability: Micrometer + Prometheus metrics, centralized logging (ELK/Cloud provider) and tracing (OpenTelemetry) for cross-service requests.  
- Notifications & Async: Optional Redis/RabbitMQ for background jobs and booking confirmations/notifications.  

**Database Schema (Prototype)**  
- `users(id, name, email, password_hash, age, weight, height)`  
- `workouts(id, user_id, date, exercise, sets, reps, weight)`  
- `foods(id, name, calories, protein, carbs, fat)`  
- `nutrition_logs(id, user_id, food_id, quantity, date)`  
- `trainers(id, name, specialization, rating, bio)`  
- `products(id, name, category, price, image_url)`

Note: in a microservice layout these tables would typically be owned by their respective services (users by user-service, workouts by workout-service, etc.).
 
 **Database Schema (Prototype)**  
 - `users(id, name, email, password_hash, age, weight, height)`  
 - `workouts(id, user_id, date, exercise, sets, reps, weight)`  
 - `foods(id, name, calories, protein, carbs, fat)`  
 - `nutrition_logs(id, user_id, food_id, quantity, date)`  
 - `trainers(id, name, specialization, rating, bio)`  
 - `products(id, name, category, price, image_url)`
 
 ---
 
 ## 7. Milestones
 
 | Sprint | Deliverables | Duration |
 |---------|--------------|-----------|
 | **Sprint 1** | Authentication + basic UI shell | 1 week |
 | **Sprint 2** | Workout logging + SQLite sync | 2 weeks |
 | **Sprint 3** | Nutrition tracking (dropdown + macros) | 2 weeks |
 | **Sprint 4** | Progress charts + goal setting | 1.5 weeks |
 | **Sprint 5** | AI chatbot integration | 1 week |
 | **Sprint 6** | Trainer marketplace (browse, select/book, chat) & Product marketplace (view-only) | 1.5 weeks |
| (Note) | Admin catalog management is backend-only API for prototype; no dedicated admin UI in this scope | |
 | **Total:** | 8–9 weeks (prototype ready) | |
 
 ---
 
 ## 8. Success Criteria
 
 - Users can:
	 - Log workouts and food entries
	 - See accurate calorie/macro totals
	 - View weight/progress graph
	 - Chat with AI for fitness help
	 - Browse trainers and products
 - Prototype runs smoothly on Android and iOS
 - No dependency on payments or social systems
 
 ---
 
 ## 9. Future Extensions
 
 Once prototype validated:
 - Add predictive analytics (progress forecasting)
 - Enable trainer booking and payments
 - Add gamification and challenges
 - Social feed and progress sharing
 - Expand chatbot with personal context (RAG)
 
 ---
 
 **End of Short-Term Prototype PRD**
