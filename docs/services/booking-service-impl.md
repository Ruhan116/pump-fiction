# Booking Service - Implementation Guide

**Service:** booking-service
**Base Path:** `/bookings`
**Port:** 8087
**Database Schema:** `bookings` (owned)

---

## Overview

The booking-service manages trainer booking requests, confirmations, and cancellations. It coordinates between users and trainers, emits events for other services, and maintains booking status.

---

## Database Connection

**Supabase PostgreSQL Connection:**
- Standard configuration

**Tables Used:**
- `bookings` - FULL ACCESS (owned)

**Note:** This service doesn't own trainer or user data but references their IDs.

---

## API Endpoints Implementation

### POST `/bookings` - Create Booking Request

**Purpose:** User creates a booking request with a trainer.

**Authentication:** Requires valid JWT.

**Request Body:**
```json
{
  "trainerId": "uuid",
  "startTime": "2025-10-30T10:00:00Z",
  "endTime": "2025-10-30T11:00:00Z",
  "notes": "I want to focus on strength training"
}
```

**Implementation Strategy:**

1. **Extract User ID:**
   - Get from JWT
   - This becomes the `user_id` for the booking

2. **Input Validation:**
   - `trainerId`: Valid UUID, not blank
   - `startTime`: Valid ISO-8601 datetime, not in past
   - `endTime`: Must be after startTime
   - Duration: Reasonable length (15 min to 4 hours)
   - `notes`: Optional, max 500 characters

3. **Check Trainer Exists:**
   - Optional: Query trainer-service or verify in trainers table
   - For prototype, trust the trainerId

4. **Check Availability (Important):**
   - Query trainer-service for trainer's availability
   - OR query trainer_availability table directly:
     ```sql
     SELECT id FROM trainer_availability
     WHERE trainer_id = ?
       AND start_time = ?
       AND end_time = ?
       AND is_booked = FALSE
     ```
   - If slot not available, return 409 Conflict

5. **Check for Overlapping Bookings:**
   - Ensure trainer doesn't have overlapping booking:
     ```sql
     SELECT COUNT(*) FROM bookings
     WHERE trainer_id = ?
       AND status IN ('REQUESTED', 'CONFIRMED')
       AND (
         (start_time <= ? AND end_time > ?) OR
         (start_time < ? AND end_time >= ?) OR
         (start_time >= ? AND end_time <= ?)
       )
     ```
   - If overlap exists, return 409 Conflict

6. **Create Booking:**
   - Generate UUID for booking ID
   - Insert into `bookings`:
     ```sql
     INSERT INTO bookings (id, user_id, trainer_id, start_time, end_time,
                          status, notes, created_at, updated_at)
     VALUES (gen_random_uuid(), ?, ?, ?, ?, 'REQUESTED', ?,
             CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
     ```

7. **Kafka Event:**
   - Publish `booking.requested` event
   - Topic: `booking.requested`
   - Key: trainer_id (for partitioning)
   - Payload:
     ```json
     {
       "bookingId": "uuid",
       "userId": "uuid",
       "trainerId": "uuid",
       "startTime": "ISO-8601",
       "endTime": "ISO-8601",
       "status": "REQUESTED",
       "occurredAt": "ISO-8601"
     }
     ```
   - Consumed by: notification-service (future) to notify trainer

8. **Response:**
   - Return 201 Created
   - Location header: `/bookings/{bookingId}`
   - Body:
     ```json
     {
       "bookingId": "uuid",
       "userId": "uuid",
       "trainerId": "uuid",
       "startTime": "ISO-8601",
       "endTime": "ISO-8601",
       "status": "REQUESTED",
       "notes": "...",
       "createdAt": "ISO-8601",
       "updatedAt": "ISO-8601"
     }
     ```

**Error Handling:**
- 400: Invalid input (past date, end before start)
- 401: Invalid JWT
- 404: Trainer not found
- 409: Time slot not available or overlapping booking
- 500: Database error

---

### GET `/bookings/{bookingId}` - Get Booking Details

**Purpose:** Retrieve specific booking details.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `bookingId` - UUID of the booking

**Implementation Strategy:**

1. **Extract User ID and Roles:**
   - Get from JWT
   - Check if user is USER, TRAINER, or ADMIN

2. **Authorization:**
   - Query booking:
     ```sql
     SELECT id, user_id, trainer_id, start_time, end_time, status, notes,
            created_at, updated_at
     FROM bookings
     WHERE id = ?
     ```
   - Check if authenticated user is:
     - The user who created booking (user_id matches)
     - OR the trainer (verify trainer.user_id matches via join)
     - OR has ADMIN role
   - If none, return 404 (don't reveal booking exists)

3. **Fetch Trainer Info (Optional):**
   - Join with trainers table or query trainer-service
   - Include trainer name in response

4. **Response:**
   - Return 200 OK
   - Body: Complete booking object

**Error Handling:**
- 401: Invalid JWT
- 404: Booking not found or not authorized

---

### PATCH `/bookings/{bookingId}` - Update Booking Status

**Purpose:** Confirm or cancel a booking.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `bookingId` - UUID of the booking

**Request Body:**
```json
{
  "action": "CONFIRM"
}
```

**Valid Actions:**
- `CONFIRM` - Trainer confirms booking (changes status to CONFIRMED)
- `CANCEL` - User or trainer cancels booking (changes status to CANCELLED)

**Implementation Strategy:**

1. **Extract User ID and Roles:**
   - Get from JWT

2. **Fetch Booking:**
   - Query:
     ```sql
     SELECT id, user_id, trainer_id, start_time, end_time, status
     FROM bookings
     WHERE id = ?
     ```

3. **Authorization Logic:**
   - **For CONFIRM:**
     - Only TRAINER can confirm
     - Must be the assigned trainer for this booking
     - Query trainers table to match trainer.user_id with JWT user_id:
       ```sql
       SELECT id FROM trainers WHERE id = ? AND user_id = ?
       ```
     - Status must be REQUESTED
     - Return 403 if not authorized
   - **For CANCEL:**
     - USER (booking owner) can cancel their own booking
     - TRAINER (assigned trainer) can cancel booking
     - Status must be REQUESTED or CONFIRMED (can't cancel COMPLETED)

4. **Validate Transition:**
   - REQUESTED → CONFIRMED (trainer only)
   - REQUESTED → CANCELLED (user or trainer)
   - CONFIRMED → CANCELLED (user or trainer)
   - CONFIRMED → COMPLETED (system, not via API for prototype)
   - Invalid transitions return 400

5. **Update Status:**
   - Update booking:
     ```sql
     UPDATE bookings
     SET status = ?,
         updated_at = CURRENT_TIMESTAMP
     WHERE id = ?
     ```

6. **Kafka Events:**
   - **If CONFIRM:**
     - Publish `booking.confirmed` event
     - Consumed by: trainer-service (to mark slot as booked)
   - **If CANCEL:**
     - Publish `booking.cancelled` event
     - Consumed by: trainer-service (to unmark slot)

7. **Response:**
   - Return 200 OK
   - Body: Updated booking object

**Error Handling:**
- 400: Invalid action or transition
- 401: Invalid JWT
- 403: Not authorized (not the trainer or user)
- 404: Booking not found
- 409: Invalid status transition

---

### GET `/bookings` - List Bookings

**Purpose:** Get filtered list of bookings.

**Authentication:** Requires valid JWT.

**Query Parameters:**
- `userId` (optional): Filter by user ID (ADMIN only)
- `trainerId` (optional): Filter by trainer ID
- `status` (optional): Filter by status (REQUESTED, CONFIRMED, CANCELLED, COMPLETED)
- `from` (optional): Start date - default: today
- `to` (optional): End date - default: 30 days from now
- `page` (optional): Page number - default: 0
- `size` (optional): Page size - default: 20, max: 100

**Implementation Strategy:**

1. **Extract User ID and Roles:**
   - Get from JWT

2. **Authorization & Query Building:**
   - **If USER:**
     - Can only see their own bookings
     - Force `WHERE user_id = {authenticated_user_id}`
     - Ignore `userId` query parameter
   - **If TRAINER:**
     - Can see bookings for their trainer profile
     - Query trainers table to get trainer_id for this user_id
     - Force `WHERE trainer_id = {their_trainer_id}`
   - **If ADMIN:**
     - Can filter by any userId or trainerId
     - No forced filters

3. **Build Query:**
   - Base:
     ```sql
     SELECT id, user_id, trainer_id, start_time, end_time, status, notes,
            created_at, updated_at
     FROM bookings
     WHERE 1=1
     ```
   - Add filters:
     ```sql
     AND user_id = ?  -- if applicable
     AND trainer_id = ?  -- if applicable
     AND status = ?  -- if provided
     AND start_time >= ?  -- date range
     AND end_time <= ?
     ```
   - Order by:
     ```sql
     ORDER BY start_time DESC
     ```
   - Pagination

4. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "content": [
         {
           "bookingId": "uuid",
           "userId": "uuid",
           "trainerId": "uuid",
           "startTime": "ISO-8601",
           "endTime": "ISO-8601",
           "status": "CONFIRMED",
           "notes": "...",
           "createdAt": "ISO-8601",
           "updatedAt": "ISO-8601"
         }
       ],
       "totalElements": 5,
       "totalPages": 1,
       "currentPage": 0,
       "pageSize": 20
     }
     ```

**Error Handling:**
- 400: Invalid date range or status value
- 401: Invalid JWT
- 403: Trying to access unauthorized bookings

---

## Kafka Events Published

### Topic: `booking.requested`
- Published on POST /bookings
- Consumers: notification-service (notify trainer)

### Topic: `booking.confirmed`
- Published on PATCH /bookings/{id} with action=CONFIRM
- Consumers: trainer-service (mark slot booked), notification-service (notify user)

### Topic: `booking.cancelled`
- Published on PATCH /bookings/{id} with action=CANCEL
- Consumers: trainer-service (unmark slot), notification-service

**Event Payload (all topics):**
```json
{
  "bookingId": "uuid",
  "userId": "uuid",
  "trainerId": "uuid",
  "startTime": "ISO-8601",
  "endTime": "ISO-8601",
  "status": "CONFIRMED",
  "occurredAt": "ISO-8601"
}
```

---

## Booking Status Flow

```
REQUESTED → CONFIRMED → COMPLETED
    ↓           ↓
CANCELLED   CANCELLED
```

**Status Transitions:**
- REQUESTED: Initial state when user creates booking
- CONFIRMED: Trainer accepts the booking
- CANCELLED: User or trainer cancels (terminal state)
- COMPLETED: Booking time has passed (future: automatic or manual)

**Who Can Change Status:**
- REQUESTED → CONFIRMED: Trainer only
- REQUESTED/CONFIRMED → CANCELLED: User or trainer
- CONFIRMED → COMPLETED: System (future feature)

---

## Business Rules

1. **No Double Booking:**
   - Trainer can't have overlapping CONFIRMED bookings
   - Check before confirming

2. **Cancellation Policy:**
   - For prototype: Allow cancellation anytime
   - Future: Add time-based restrictions (e.g., 24h notice)

3. **Automatic Completion:**
   - Future: Scheduled job to mark bookings as COMPLETED after end_time passes
   - For prototype: Not implemented

4. **Trainer Availability Sync:**
   - When booking CONFIRMED: Mark availability slot as booked
   - When booking CANCELLED: Unmark availability slot
   - Use Kafka events for eventual consistency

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
SERVER_PORT=8087
SPRING_APPLICATION_NAME=booking-service
```

---

## Testing Strategy

**Unit Tests:**
- Test booking status transitions
- Test authorization logic (user vs trainer vs admin)
- Test overlap detection
- Mock repository and Kafka

**Integration Tests:**
- Use Testcontainers for PostgreSQL
- Test full booking lifecycle (request → confirm → cancel)
- Test authorization (user can't confirm, trainer can)
- Test Kafka events are published
- Test overlap prevention
- Test date filtering and pagination

---

## Startup Checklist

1. Ensure `bookings` table exists with indexes
2. Configure JWT public key
3. Test database connection
4. Test Kafka producer
5. Test booking creation and status updates
6. Verify authorization rules (trainer confirms, user/trainer cancel)
7. Test overlap prevention
8. Verify Kafka events published correctly
