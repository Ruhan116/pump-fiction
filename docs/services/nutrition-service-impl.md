# Nutrition Service - Implementation Guide

**Service:** nutrition-service
**Base Path:** `/nutrition`
**Port:** 8084
**Database Schema:** `foods`, `nutrition_logs` (owned)

---

## Overview

The nutrition-service manages food database, nutrition logging, and calorie/macro tracking. It integrates with Open Food Facts API for food search and provides daily nutrition summaries.

---

## Database Connection

**Supabase PostgreSQL Connection:**
- Standard configuration
- Connection pooling

**Tables Used:**
- `foods` - FULL ACCESS (owned)
- `nutrition_logs` - FULL ACCESS (owned)

**Note:** Goals are managed by user-service, not this service.

---

## API Endpoints Implementation

### GET `/nutrition/foods/search` - Search Foods

**Purpose:** Search for foods using Open Food Facts API and local database.

**Authentication:** Requires valid JWT.

**Query Parameters:**
- `q` (required): Search query string
- `limit` (optional): Max results - default: 20, max: 50

**Implementation Strategy:**

1. **Search Local Database First:**
   - Query `foods` table for quick results:
     ```sql
     SELECT id, name, calories, protein, carbs, fat, source
     FROM foods
     WHERE LOWER(name) LIKE LOWER(?)
     LIMIT ?
     ```
   - Use pattern: `%query%` for partial matching

2. **Call Open Food Facts API:**
   - API endpoint: `https://world.openfoodfacts.org/cgi/search.pl`
   - Parameters:
     - `search_terms={query}`
     - `search_simple=1`
     - `action=process`
     - `json=1`
     - `page_size={limit}`
   - Set User-Agent header: `PumpFiction/0.2 (contact@pumpfiction.app)`
   - Timeout: 5 seconds

3. **Parse API Response:**
   - Extract from response:
     - `product_name`
     - `nutriments.energy-kcal_100g` → calories
     - `nutriments.proteins_100g` → protein
     - `nutriments.carbohydrates_100g` → carbs
     - `nutriments.fat_100g` → fat
     - `code` → external_id
   - Skip products with missing nutriment data
   - Convert per 100g values to per serving if serving size available

4. **Cache Popular Foods:**
   - After successful search, optionally insert frequently searched foods into local database:
     ```sql
     INSERT INTO foods (id, name, calories, protein, carbs, fat, source, external_id)
     VALUES (gen_random_uuid(), ?, ?, ?, ?, ?, 'OPEN_FOOD_FACTS', ?)
     ON CONFLICT (external_id) DO NOTHING
     ```

5. **Merge Results:**
   - Combine local and API results
   - Remove duplicates (match by external_id or similar names)
   - Prioritize local database results

6. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "query": "banana",
       "results": [
         {
           "foodId": "uuid-or-external-id",
           "name": "Banana, raw",
           "calories": 89,
           "protein": 1.1,
           "carbs": 22.8,
           "fat": 0.3,
           "source": "OPEN_FOOD_FACTS"
         }
       ]
     }
     ```

**Error Handling:**
- 400: Missing search query
- 401: Invalid JWT
- 503: Open Food Facts API unavailable (fallback to local DB only)

**Fallback Strategy:**
- If API fails, return only local results
- Log API failures for monitoring
- Don't block user from using the service

---

### POST `/nutrition/logs` - Add Nutrition Log

**Purpose:** Log food consumption.

**Authentication:** Requires valid JWT.

**Request Body:**
```json
{
  "foodId": "uuid",
  "quantity": 150.0,
  "date": "2025-10-30"
}
```

**Implementation Strategy:**

1. **Extract User ID:**
   - Get from JWT

2. **Input Validation:**
   - `foodId`: Valid UUID, must exist in `foods` table
   - `quantity`: Positive decimal (grams), 0.01-10000
   - `date`: Valid date, not in far future
   - Return 400 if validation fails

3. **Verify Food Exists:**
   - Query `foods` table:
     ```sql
     SELECT id FROM foods WHERE id = ?
     ```
   - If not found, return 404 with message "Food not found"

4. **Database Insert:**
   - Insert into `nutrition_logs`:
     ```sql
     INSERT INTO nutrition_logs (id, user_id, food_id, quantity, date, created_at)
     VALUES (gen_random_uuid(), ?, ?, ?, ?, CURRENT_TIMESTAMP)
     ```

5. **Kafka Event:**
   - Publish `nutrition.logged` event
   - Payload:
     ```json
     {
       "logId": "uuid",
       "userId": "uuid",
       "foodId": "uuid",
       "quantity": 150.0,
       "date": "2025-10-30",
       "occurredAt": "ISO-8601"
     }
     ```

6. **Response:**
   - Return 201 Created
   - Location header: `/nutrition/logs/{logId}`
   - Body: Complete log object with food details

**Error Handling:**
- 400: Invalid input (negative quantity, invalid date)
- 401: Invalid JWT
- 404: Food not found
- 500: Database error

---

### GET `/nutrition/logs` - List Nutrition Logs

**Purpose:** Get user's nutrition logs with filters.

**Authentication:** Requires valid JWT.

**Query Parameters:**
- `date` (optional): Specific date - returns logs for that day only
- `from` (optional): Start date - default: today
- `to` (optional): End date - default: today
- `page` (optional): Page number - default: 0
- `size` (optional): Page size - default: 50, max: 200

**Implementation Strategy:**

1. **Extract User ID:**
   - Get from JWT

2. **Build Query:**
   - Base query:
     ```sql
     SELECT nl.id, nl.user_id, nl.food_id, nl.quantity, nl.date, nl.created_at,
            f.name, f.calories, f.protein, f.carbs, f.fat
     FROM nutrition_logs nl
     JOIN foods f ON nl.food_id = f.id
     WHERE nl.user_id = ?
     ```
   - Add date filters:
     ```sql
     AND nl.date >= ? AND nl.date <= ?
     ```
   - Order by date and created_at:
     ```sql
     ORDER BY nl.date DESC, nl.created_at DESC
     ```
   - Pagination

3. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "content": [
         {
           "logId": "uuid",
           "foodId": "uuid",
           "foodName": "Banana, raw",
           "quantity": 150.0,
           "date": "2025-10-30",
           "calories": 134,
           "protein": 1.65,
           "carbs": 34.2,
           "fat": 0.45,
           "createdAt": "ISO-8601"
         }
       ],
       "totalElements": 25,
       "totalPages": 1,
       "currentPage": 0,
       "pageSize": 50
     }
     ```

**Note:** Calculate actual nutrients based on quantity:
- Actual calories = (food.calories / 100) * quantity
- Same for protein, carbs, fat

**Error Handling:**
- 400: Invalid date range
- 401: Invalid JWT

---

### DELETE `/nutrition/logs/{id}` - Delete Nutrition Log

**Purpose:** Remove a nutrition log entry.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `id` - UUID of the nutrition log

**Implementation Strategy:**

1. **Authorization:**
   - Verify log belongs to authenticated user:
     ```sql
     SELECT user_id FROM nutrition_logs WHERE id = ?
     ```
   - If not owner, return 404

2. **Delete:**
   - Hard delete:
     ```sql
     DELETE FROM nutrition_logs WHERE id = ? AND user_id = ?
     ```

3. **Kafka Event:**
   - Publish `nutrition.deleted` event (optional for prototype)

4. **Response:**
   - Return 204 No Content

**Error Handling:**
- 401: Invalid JWT
- 404: Log not found or not owned by user

---

### GET `/nutrition/summary/daily` - Daily Nutrition Summary

**Purpose:** Get aggregated calorie and macro totals for a specific day.

**Authentication:** Requires valid JWT.

**Query Parameters:**
- `date` (optional): Date to summarize - default: today

**Implementation Strategy:**

1. **Extract User ID:**
   - Get from JWT

2. **Aggregate Query:**
   - Join nutrition_logs with foods and calculate totals:
     ```sql
     SELECT
       SUM((f.calories / 100.0) * nl.quantity) as total_calories,
       SUM((f.protein / 100.0) * nl.quantity) as total_protein,
       SUM((f.carbs / 100.0) * nl.quantity) as total_carbs,
       SUM((f.fat / 100.0) * nl.quantity) as total_fat,
       COUNT(*) as food_count
     FROM nutrition_logs nl
     JOIN foods f ON nl.food_id = f.id
     WHERE nl.user_id = ? AND nl.date = ?
     GROUP BY nl.user_id
     ```

3. **Fetch User Goals (Optional):**
   - Make HTTP call to user-service `/users/{userId}/goals`
   - OR subscribe to `user.goals.updated` Kafka event and cache locally
   - Compare actual vs target
   - Calculate percentage: `(actual / target) * 100`

4. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "userId": "uuid",
       "date": "2025-10-30",
       "totalCalories": 1850,
       "totalProtein": 120.5,
       "totalCarbs": 180.2,
       "totalFat": 55.3,
       "foodCount": 8,
       "goals": {
         "targetCalories": 2000,
         "targetProtein": 150,
         "targetCarbs": 200,
         "targetFat": 60,
         "caloriesProgress": 92.5,
         "proteinProgress": 80.3,
         "carbsProgress": 90.1,
         "fatProgress": 92.2
       }
     }
     ```

**If No Logs:**
- Return 200 with all values as 0
- Don't return 404

**Error Handling:**
- 400: Invalid date format
- 401: Invalid JWT

---

## External API Integration

### Open Food Facts API

**Base URL:** `https://world.openfoodfacts.org/cgi/search.pl`

**RestTemplate Configuration:**
```java
// Bean configuration
@Bean
public RestTemplate openFoodFactsRestTemplate() {
    var restTemplate = new RestTemplate();

    // Set timeout
    var factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(5000);
    factory.setReadTimeout(5000);
    restTemplate.setRequestFactory(factory);

    // Add User-Agent interceptor
    restTemplate.getInterceptors().add((request, body, execution) -> {
        request.getHeaders().add("User-Agent", "PumpFiction/0.2 (contact@pumpfiction.app)");
        return execution.execute(request, body);
    });

    return restTemplate;
}
```

**Error Handling:**
- Catch `RestClientException` for network errors
- Return empty results on API failure
- Log errors but don't fail user request
- Consider circuit breaker pattern (Resilience4j) for production

**Response Parsing:**
- API returns JSON with `products` array
- Each product has `nutriments` object
- Values are per 100g
- Some products have incomplete data - filter out

---

## Kafka Events Published

### Topic: `nutrition.logged`
- Published on POST /nutrition/logs
- Consumers: analytics-service (future)

### Topic: `nutrition.deleted`
- Published on DELETE /nutrition/logs/{id}
- Consumers: analytics-service (future)

---

## Database Indexes

```sql
-- Index for user's nutrition logs (most common query)
CREATE INDEX idx_nutrition_logs_user_date ON nutrition_logs(user_id, date DESC);

-- Index for food references
CREATE INDEX idx_nutrition_logs_food ON nutrition_logs(food_id);

-- Index for food search
CREATE INDEX idx_foods_name ON foods(name);

-- Index for external ID lookup
CREATE INDEX idx_foods_external_id ON foods(external_id) WHERE external_id IS NOT NULL;
```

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

# Open Food Facts API
OPEN_FOOD_FACTS_BASE_URL=https://world.openfoodfacts.org/cgi/search.pl
OPEN_FOOD_FACTS_TIMEOUT=5000

# Application
SERVER_PORT=8084
SPRING_APPLICATION_NAME=nutrition-service
```

---

## Testing Strategy

**Unit Tests:**
- Test daily summary calculation
- Test API response parsing
- Mock Open Food Facts API
- Mock repository and Kafka

**Integration Tests:**
- Use Testcontainers for PostgreSQL
- Test full nutrition logging flow
- Test daily summary aggregation
- Test food search with local DB
- Use WireMock for Open Food Facts API

**Test Data:**
- Seed `foods` table with common foods
- Create test nutrition logs for various dates
- Test edge cases: empty days, high quantity values

---

## Startup Checklist

1. Ensure `foods` and `nutrition_logs` tables exist with indexes
2. Optionally seed `foods` table with common items
3. Configure JWT public key
4. Test Open Food Facts API connectivity
5. Test database connection
6. Test Kafka producer
7. Test food search (local + API)
8. Test nutrition logging and daily summary
9. Verify calculations are correct (per 100g conversion)
