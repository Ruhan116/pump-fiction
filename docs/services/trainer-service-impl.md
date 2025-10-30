# Trainer Service - Implementation Guide

**Service:** trainer-service
**Base Path:** `/trainers`
**Port:** 8086
**Database Schema:** `trainers`, `trainer_availability`, `messages` (owned)

---

## Overview

The trainer-service manages trainer profiles, availability, and messaging between users and trainers. It supports trainer discovery, profile management, and communication features.

---

## Database Connection

**Supabase PostgreSQL Connection:**
- Standard configuration

**Tables Used:**
- `trainers` - FULL ACCESS (owned)
- `trainer_availability` - FULL ACCESS (owned)
- `messages` - FULL ACCESS (owned)

**Note:** `users` table is owned by auth-service. Trainers have `role='TRAINER'` in users table.

---

## API Endpoints Implementation

### GET `/trainers` - Browse Trainers

**Purpose:** List verified trainers with filtering and search.

**Authentication:** Requires valid JWT.

**Query Parameters:**
- `specialization` (optional): Filter by specialization (e.g., "strength", "yoga")
- `ratingMin` (optional): Minimum rating (0.0-5.0)
- `q` (optional): Search query (name, bio, specialization)
- `page` (optional): Page number - default: 0
- `size` (optional): Page size - default: 20, max: 50

**Implementation Strategy:**

1. **Build Query:**
   - Base query (only verified trainers):
     ```sql
     SELECT id, user_id, name, bio, specialization, rating, rating_count,
            verified, created_at, updated_at
     FROM trainers
     WHERE verified = TRUE
     ```

2. **Apply Filters:**
   - Specialization filter (case-insensitive):
     ```sql
     AND LOWER(specialization) = LOWER(?)
     ```
   - Rating filter:
     ```sql
     AND rating >= ?
     ```
   - Search query (matches name, bio, or specialization):
     ```sql
     AND (LOWER(name) LIKE LOWER(?) OR
          LOWER(bio) LIKE LOWER(?) OR
          LOWER(specialization) LIKE LOWER(?))
     ```

3. **Sorting:**
   - Default sort: rating DESC
   - Alternative sorts: name ASC, created_at DESC

4. **Pagination:**
   - Apply LIMIT and OFFSET

5. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "content": [
         {
           "trainerId": "uuid",
           "name": "Jane Smith",
           "bio": "Certified strength coach with 10 years experience",
           "specialization": "Strength Training",
           "rating": 4.8,
           "ratingCount": 42,
           "verified": true
         }
       ],
       "totalElements": 15,
       "totalPages": 1,
       "currentPage": 0,
       "pageSize": 20
     }
     ```

**Error Handling:**
- 400: Invalid rating range or page parameters
- 401: Invalid JWT

---

### GET `/trainers/{trainerId}` - Get Trainer Profile

**Purpose:** Retrieve detailed trainer profile.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `trainerId` - UUID of the trainer

**Implementation Strategy:**

1. **Fetch Trainer:**
   - Query:
     ```sql
     SELECT id, user_id, name, bio, specialization, rating, rating_count,
            verified, created_at, updated_at
     FROM trainers
     WHERE id = ? AND verified = TRUE
     ```
   - Only return verified trainers to regular users

2. **Response:**
   - Return 200 OK
   - Body: Full trainer object

**Error Handling:**
- 401: Invalid JWT
- 404: Trainer not found or not verified

---

### GET `/trainers/{trainerId}/availability` - Get Availability

**Purpose:** Retrieve trainer's available time slots.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `trainerId` - UUID of the trainer

**Query Parameters:**
- `from` (optional): Start date - default: today
- `to` (optional): End date - default: 7 days from now

**Implementation Strategy:**

1. **Query Availability:**
   - Fetch slots within date range:
     ```sql
     SELECT id, trainer_id, start_time, end_time, is_booked, created_at
     FROM trainer_availability
     WHERE trainer_id = ?
       AND start_time >= ?
       AND end_time <= ?
       AND is_booked = FALSE
     ORDER BY start_time ASC
     ```
   - Only show unbooked slots to users

2. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "trainerId": "uuid",
       "periodStart": "2025-10-30",
       "periodEnd": "2025-11-06",
       "availableSlots": [
         {
           "slotId": "uuid",
           "startTime": "2025-10-30T10:00:00Z",
           "endTime": "2025-10-30T11:00:00Z"
         },
         {
           "slotId": "uuid",
           "startTime": "2025-10-30T14:00:00Z",
           "endTime": "2025-10-30T15:00:00Z"
         }
       ]
     }
     ```

**Error Handling:**
- 400: Invalid date range
- 401: Invalid JWT
- 404: Trainer not found

---

### PUT `/trainers/{trainerId}/availability` - Update Availability (TRAINER Only)

**Purpose:** Trainer updates their own availability slots.

**Authentication:** Requires valid JWT with TRAINER role.

**Path Parameter:**
- `trainerId` - UUID of the trainer

**Request Body:**
```json
{
  "slots": [
    {
      "startTime": "2025-10-30T10:00:00Z",
      "endTime": "2025-10-30T11:00:00Z"
    },
    {
      "startTime": "2025-10-30T14:00:00Z",
      "endTime": "2025-10-30T15:00:00Z"
    }
  ]
}
```

**Implementation Strategy:**

1. **Authorization:**
   - Extract user ID from JWT
   - Verify trainer belongs to this user:
     ```sql
     SELECT user_id FROM trainers WHERE id = ?
     ```
   - Check if authenticated user matches trainer's user_id
   - Check if user has TRAINER role (from JWT roles claim)
   - Return 403 if not authorized

2. **Input Validation:**
   - Each slot: `endTime > startTime`
   - No overlapping slots
   - Start time not in past
   - Max 100 slots per request

3. **Replace Strategy (Simplest for Prototype):**
   - Delete existing future availability:
     ```sql
     DELETE FROM trainer_availability
     WHERE trainer_id = ? AND start_time >= CURRENT_TIMESTAMP AND is_booked = FALSE
     ```
   - Insert new slots:
     ```sql
     INSERT INTO trainer_availability (id, trainer_id, start_time, end_time, is_booked, created_at)
     VALUES (gen_random_uuid(), ?, ?, ?, FALSE, CURRENT_TIMESTAMP)
     ```

4. **Kafka Event (Optional):**
   - Publish `trainer.availability.updated` event

5. **Response:**
   - Return 200 OK
   - Body: List of created slots

**Error Handling:**
- 400: Invalid slots (overlapping, past dates, end before start)
- 401: Invalid JWT
- 403: Not authorized (not the trainer or not TRAINER role)
- 404: Trainer not found

---

### PATCH `/trainers/{trainerId}` - Update Trainer Profile (TRAINER Only)

**Purpose:** Trainer updates their own profile.

**Authentication:** Requires valid JWT with TRAINER role.

**Path Parameter:**
- `trainerId` - UUID of the trainer

**Request Body (partial update):**
```json
{
  "bio": "Updated bio text",
  "specialization": "Strength & Conditioning"
}
```

**Implementation Strategy:**

1. **Authorization:**
   - Same as availability update
   - Trainer can only update their own profile

2. **Input Validation:**
   - Bio: max 1000 characters
   - Specialization: max 255 characters
   - Name: max 255 characters (if allowing name updates)

3. **Partial Update:**
   - Update only provided fields:
     ```sql
     UPDATE trainers
     SET bio = COALESCE(?, bio),
         specialization = COALESCE(?, specialization),
         updated_at = CURRENT_TIMESTAMP
     WHERE id = ? AND user_id = ?
     ```

4. **Restricted Fields:**
   - Can't update: `rating`, `rating_count`, `verified`
   - These are managed by admin or system

5. **Response:**
   - Return 200 OK
   - Body: Updated trainer profile

**Error Handling:**
- 400: Invalid input (too long)
- 401: Invalid JWT
- 403: Not authorized
- 404: Trainer not found

---

### GET `/trainers/{trainerId}/messages` - Get Messages

**Purpose:** Get conversation between user and trainer.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `trainerId` - UUID of the trainer

**Query Parameters:**
- `page` (optional): Page number - default: 0
- `size` (optional): Page size - default: 50, max: 100

**Implementation Strategy:**

1. **Extract User ID:**
   - Get from JWT

2. **Authorization:**
   - User can only see messages where they are sender or recipient
   - Query:
     ```sql
     SELECT id, user_id, trainer_id, sender_type, content, read, created_at
     FROM messages
     WHERE trainer_id = ? AND user_id = ?
     ORDER BY created_at DESC
     LIMIT ? OFFSET ?
     ```

3. **Mark as Read (Optional):**
   - If authenticated user is trainer, mark unread messages as read:
     ```sql
     UPDATE messages
     SET read = TRUE
     WHERE trainer_id = ? AND user_id = ? AND sender_type = 'USER' AND read = FALSE
     ```

4. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "trainerId": "uuid",
       "userId": "uuid",
       "messages": [
         {
           "messageId": "uuid",
           "senderType": "USER",
           "content": "Hi, I'm interested in training",
           "read": true,
           "createdAt": "ISO-8601"
         },
         {
           "messageId": "uuid",
           "senderType": "TRAINER",
           "content": "Great! Let me know your goals",
           "read": true,
           "createdAt": "ISO-8601"
         }
       ],
       "totalMessages": 8,
       "currentPage": 0,
       "pageSize": 50
     }
     ```

**Error Handling:**
- 401: Invalid JWT
- 404: No messages found

---

### POST `/trainers/{trainerId}/messages` - Send Message

**Purpose:** Send message to trainer.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `trainerId` - UUID of the trainer

**Request Body:**
```json
{
  "content": "Hi, I'm interested in strength training"
}
```

**Implementation Strategy:**

1. **Extract User ID and Role:**
   - Get from JWT
   - Determine if sender is USER or TRAINER

2. **Authorization:**
   - If USER: Can send to any trainer
   - If TRAINER: Can only reply to messages (must match trainer_id)

3. **Input Validation:**
   - Content: not blank, max 2000 characters

4. **Verify Trainer Exists:**
   - Query:
     ```sql
     SELECT id FROM trainers WHERE id = ? AND verified = TRUE
     ```

5. **Insert Message:**
   - Insert into `messages`:
     ```sql
     INSERT INTO messages (id, user_id, trainer_id, sender_type, content, read, created_at)
     VALUES (gen_random_uuid(), ?, ?, ?, ?, FALSE, CURRENT_TIMESTAMP)
     ```
   - `sender_type`: 'USER' or 'TRAINER' based on JWT role
   - `user_id`: Always the end user (even if trainer is sending)

6. **Kafka Event:**
   - Publish `trainer.message.created` event
   - Payload:
     ```json
     {
       "messageId": "uuid",
       "userId": "uuid",
       "trainerId": "uuid",
       "senderType": "USER",
       "createdAt": "ISO-8601"
     }
     ```
   - Don't include content (privacy)
   - Used for notifications

7. **Response:**
   - Return 201 Created
   - Body: Created message object

**Error Handling:**
- 400: Invalid input (blank message, too long)
- 401: Invalid JWT
- 403: Trainer trying to initiate conversation (only reply)
- 404: Trainer not found

---

## Kafka Consumer

### Topic: `booking.confirmed`

**Purpose:** Update trainer availability when booking is confirmed.

**Event Payload:**
```json
{
  "bookingId": "uuid",
  "userId": "uuid",
  "trainerId": "uuid",
  "startTime": "ISO-8601",
  "endTime": "ISO-8601",
  "status": "CONFIRMED"
}
```

**Implementation Strategy:**

1. **Mark Slot as Booked:**
   - Update availability:
     ```sql
     UPDATE trainer_availability
     SET is_booked = TRUE
     WHERE trainer_id = ?
       AND start_time = ?
       AND end_time = ?
       AND is_booked = FALSE
     ```

2. **Idempotency:**
   - Check if already booked
   - Don't fail if already processed

---

## Kafka Events Published

### Topic: `trainer.profile.viewed`
- Published on GET /trainers/{trainerId}
- For analytics

### Topic: `trainer.message.created`
- Published on POST /trainers/{trainerId}/messages
- For notifications

### Topic: `trainer.availability.updated`
- Published on PUT /trainers/{trainerId}/availability
- For booking service sync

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
SERVER_PORT=8086
SPRING_APPLICATION_NAME=trainer-service
```

---

## Testing Strategy

**Unit Tests:**
- Test trainer filtering and search
- Test availability slot validation (no overlaps)
- Test authorization (trainer owns profile)
- Mock repository and Kafka

**Integration Tests:**
- Use Testcontainers for PostgreSQL
- Test trainer profile CRUD
- Test availability management
- Test messaging flow
- Test Kafka consumer for booking.confirmed
- Verify authorization rules

---

## Startup Checklist

1. Ensure `trainers`, `trainer_availability`, `messages` tables exist
2. Seed database with test trainers (verified=true)
3. Configure JWT public key
4. Test database connection
5. Test Kafka producer and consumer
6. Verify authorization (trainers can only edit own profile)
7. Test messaging between users and trainers
8. Test availability slot management
