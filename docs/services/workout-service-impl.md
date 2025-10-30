# Workout Service - Implementation Guide

**Service:** workout-service
**Base Path:** `/workouts`
**Port:** 8083
**Database Schema:** `workouts` (owned)

---

## Overview

The workout-service manages all workout logging and tracking. Users can create, read, update, and delete workout entries. It provides weekly volume summaries for progress tracking.

---

## Database Connection

**Supabase PostgreSQL Connection:**
- Standard Spring Data JPA configuration
- Connection pooling via HikariCP
- Use environment variables for credentials

**Tables Used:**
- `workouts` - FULL ACCESS (owned by this service)

**Important:** Each workout log is tied to a `user_id`. This service doesn't validate if user exists (trusts JWT).

---

## API Endpoints Implementation

### POST `/workouts` - Create Workout Log

**Purpose:** Log a new workout entry.

**Authentication:** Requires valid JWT.

**Request Body:**
```json
{
  "date": "2025-10-30",
  "exercise": "Bench Press",
  "sets": 3,
  "reps": 10,
  "weight": 100.0
}
```

**Implementation Strategy:**

1. **Extract User ID:**
   - Get user ID from JWT `sub` claim
   - This becomes the `user_id` for the workout

2. **Input Validation:**
   - `date`: Valid date format (ISO-8601), not in far future
   - `exercise`: Not blank, max 255 characters
   - `sets`: Integer, minimum 1, maximum 100
   - `reps`: Integer, minimum 1, maximum 1000
   - `weight`: Decimal, minimum 0 (bodyweight exercises), maximum 9999.99
   - Return 400 if validation fails

3. **Database Insert:**
   - Generate UUID for workout ID
   - Insert into `workouts` table:
     ```sql
     INSERT INTO workouts (id, user_id, date, exercise, sets, reps, weight,
                          created_at, updated_at)
     VALUES (gen_random_uuid(), ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
     ```

4. **Kafka Event:**
   - Publish `workout.logged` event
   - Topic: `workout.logged`
   - Key: user_id (for partitioning)
   - Payload:
     ```json
     {
       "workoutId": "uuid",
       "userId": "uuid",
       "date": "2025-10-30",
       "exercise": "Bench Press",
       "sets": 3,
       "reps": 10,
       "weight": 100.0,
       "occurredAt": "ISO-8601"
     }
     ```

5. **Response:**
   - Return 201 Created
   - Location header: `/workouts/{workoutId}`
   - Body: Complete workout object with generated ID and timestamps

**Error Handling:**
- 400: Invalid input (negative sets/reps, invalid date)
- 401: Invalid JWT
- 500: Database error

---

### GET `/workouts` - List Workouts

**Purpose:** Get paginated list of user's workouts with optional filters.

**Authentication:** Requires valid JWT.

**Query Parameters:**
- `from` (optional): Start date (ISO format) - default: 30 days ago
- `to` (optional): End date (ISO format) - default: today
- `exercise` (optional): Filter by exercise name (partial match)
- `page` (optional): Page number (0-indexed) - default: 0
- `size` (optional): Page size - default: 20, max: 100

**Implementation Strategy:**

1. **Extract User ID:**
   - Get from JWT (users can only see their own workouts)

2. **Build Query with Filters:**
   - Base query:
     ```sql
     SELECT id, user_id, date, exercise, sets, reps, weight, created_at, updated_at
     FROM workouts
     WHERE user_id = ?
     ```
   - Add date range filter:
     ```sql
     AND date >= ? AND date <= ?
     ```
   - Add exercise filter (case-insensitive):
     ```sql
     AND LOWER(exercise) LIKE LOWER(?)
     ```
   - Order by date descending:
     ```sql
     ORDER BY date DESC, created_at DESC
     ```
   - Add pagination:
     ```sql
     LIMIT ? OFFSET ?
     ```

3. **Pagination:**
   - Use Spring Data JPA's `Pageable` interface
   - Calculate offset: `page * size`
   - Query total count for pagination metadata

4. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "content": [
         {
           "id": "uuid",
           "date": "2025-10-30",
           "exercise": "Bench Press",
           "sets": 3,
           "reps": 10,
           "weight": 100.0,
           "createdAt": "ISO-8601",
           "updatedAt": "ISO-8601"
         }
       ],
       "totalElements": 45,
       "totalPages": 3,
       "currentPage": 0,
       "pageSize": 20
     }
     ```

**Error Handling:**
- 400: Invalid date format or page parameters
- 401: Invalid JWT

---

### GET `/workouts/{id}` - Get Workout by ID

**Purpose:** Retrieve a specific workout log.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `id` - UUID of the workout

**Implementation Strategy:**

1. **Extract User ID:**
   - Get from JWT

2. **Fetch Workout:**
   - Query:
     ```sql
     SELECT id, user_id, date, exercise, sets, reps, weight, created_at, updated_at
     FROM workouts
     WHERE id = ? AND user_id = ?
     ```
   - IMPORTANT: Include `user_id` in WHERE clause (users can only access their own workouts)

3. **Response:**
   - Return 200 OK if found
   - Body: Complete workout object

**Error Handling:**
- 401: Invalid JWT
- 404: Workout not found OR user doesn't own this workout (don't reveal which)

---

### PATCH `/workouts/{id}` - Update Workout

**Purpose:** Update an existing workout log (partial update).

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `id` - UUID of the workout

**Request Body (partial):**
```json
{
  "exercise": "Incline Bench Press",
  "sets": 4,
  "reps": 8,
  "weight": 90.0
}
```

**Implementation Strategy:**

1. **Authorization:**
   - Extract user ID from JWT
   - Verify workout belongs to this user:
     ```sql
     SELECT user_id FROM workouts WHERE id = ?
     ```
   - If not owner, return 404 (not 403, don't reveal workout exists)

2. **Input Validation:**
   - Same validation rules as POST
   - Only validate fields that are present in request

3. **Partial Update:**
   - Only update provided fields
   - Update `updated_at` timestamp
   - Query:
     ```sql
     UPDATE workouts
     SET exercise = COALESCE(?, exercise),
         sets = COALESCE(?, sets),
         reps = COALESCE(?, reps),
         weight = COALESCE(?, weight),
         updated_at = CURRENT_TIMESTAMP
     WHERE id = ? AND user_id = ?
     ```

4. **Kafka Event:**
   - Publish `workout.updated` event
   - Same structure as `workout.logged`

5. **Response:**
   - Return 200 OK
   - Body: Updated workout object

**Error Handling:**
- 400: Invalid input
- 401: Invalid JWT
- 404: Workout not found or not owned by user

---

### DELETE `/workouts/{id}` - Delete Workout

**Purpose:** Delete a workout log.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `id` - UUID of the workout

**Implementation Strategy:**

1. **Authorization:**
   - Verify workout belongs to authenticated user
   - Query to check ownership:
     ```sql
     SELECT user_id FROM workouts WHERE id = ?
     ```
   - If not owner, return 404

2. **Delete Operation:**
   - Hard delete (not soft delete for prototype):
     ```sql
     DELETE FROM workouts WHERE id = ? AND user_id = ?
     ```

3. **Kafka Event:**
   - Publish `workout.deleted` event
   - Payload:
     ```json
     {
       "workoutId": "uuid",
       "userId": "uuid",
       "occurredAt": "ISO-8601"
     }
     ```

4. **Response:**
   - Return 204 No Content

**Error Handling:**
- 401: Invalid JWT
- 404: Workout not found or not owned by user

---

### GET `/workouts/summary/weekly` - Weekly Volume Summary

**Purpose:** Get weekly workout volume trends for progress charts.

**Authentication:** Requires valid JWT.

**Query Parameters:**
- `weeks` (optional): Number of weeks to include - default: 12, max: 52
- `from` (optional): Start date - default: calculated from weeks
- `to` (optional): End date - default: today

**Implementation Strategy:**

1. **Extract User ID:**
   - Get from JWT

2. **Calculate Date Range:**
   - If `weeks` provided: Calculate from date as `today - (weeks * 7 days)`
   - Use `from` and `to` if provided, override weeks

3. **Aggregate by Week:**
   - Query to group workouts by week:
     ```sql
     SELECT DATE_TRUNC('week', date) as week_start,
            COUNT(*) as workout_count,
            SUM(sets * reps * weight) as total_volume
     FROM workouts
     WHERE user_id = ?
       AND date >= ?
       AND date <= ?
     GROUP BY DATE_TRUNC('week', date)
     ORDER BY week_start DESC
     ```

4. **Calculate Volume:**
   - Volume formula: `sets * reps * weight`
   - Sum all exercises within each week
   - Handle bodyweight exercises (weight = 0) separately if needed

5. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "userId": "uuid",
       "periodStart": "2025-08-01",
       "periodEnd": "2025-10-30",
       "weeks": [
         {
           "weekStart": "2025-10-28",
           "workoutCount": 4,
           "totalVolume": 12000.0
         },
         {
           "weekStart": "2025-10-21",
           "workoutCount": 3,
           "totalVolume": 9500.0
         }
       ]
     }
     ```

**Alternative:** Group by date (daily) instead of week for more granular charts.

**Error Handling:**
- 400: Invalid date range or weeks parameter
- 401: Invalid JWT

---

## Kafka Events Published

### Topic: `workout.logged`
- Published on POST /workouts
- Consumers: analytics-service (future)

### Topic: `workout.updated`
- Published on PATCH /workouts/{id}
- Consumers: analytics-service (future)

### Topic: `workout.deleted`
- Published on DELETE /workouts/{id}
- Consumers: analytics-service (future)

**Kafka Configuration:**
- Key: user_id (ensures ordering per user)
- JSON serialization
- Acks: all
- Enable idempotence

---

## Database Indexes

**Critical for Performance:**

```sql
-- Index for user's workout list (most common query)
CREATE INDEX idx_workouts_user_date ON workouts(user_id, date DESC);

-- Index for exercise filtering
CREATE INDEX idx_workouts_exercise ON workouts(exercise);
```

These indexes are already defined in architecture.md section 4.1. Ensure they exist.

---

## Security Configuration

**JWT Validation:**
- Configure OAuth2 Resource Server
- Validate using public key from auth-service
- Extract user ID from `sub` claim

**Authorization:**
- All endpoints require authentication
- Users can only access their own workouts
- No admin override (even admins can't see other users' workouts in prototype)

---

## Environment Variables

```
# Database
DATABASE_URL=jdbc:postgresql://db.xxxx.supabase.co:5432/postgres
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=<secret>

# JWT Validation
JWT_PUBLIC_KEY=<RSA public key PEM>
JWT_ISSUER=pump-fiction-auth

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Application
SERVER_PORT=8083
SPRING_APPLICATION_NAME=workout-service
```

---

## Testing Strategy

**Unit Tests:**
- Test workout CRUD logic
- Test weekly volume calculation
- Test date filtering and pagination
- Mock repository and Kafka

**Integration Tests:**
- Use Testcontainers for PostgreSQL
- Test full CRUD flow
- Test pagination with various page sizes
- Test weekly summary with real aggregations
- Verify Kafka events are published
- Test authorization (user can't access others' workouts)

**Test Data:**
- Create test workouts with various dates
- Test edge cases: bodyweight exercises (weight = 0)
- Test large datasets for pagination performance

---

## Startup Checklist

1. Ensure `workouts` table exists in Supabase with indexes
2. Configure JWT public key for validation
3. Test database connection and verify indexes
4. Test Kafka producer connection
5. Test workout CRUD operations with Postman
6. Verify authorization (cross-user access blocked)
7. Test weekly summary calculation
8. Check that Kafka events are published correctly
