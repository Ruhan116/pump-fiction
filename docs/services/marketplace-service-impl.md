# Marketplace Service - Implementation Guide

**Service:** marketplace-service
**Base Path:** `/marketplace`
**Port:** 8088
**Database Schema:** `products` (owned)

---

## Overview

The marketplace-service manages the product catalog for fitness gear, apparel, and supplements. It supports browsing, searching, and admin-only product management. No payment processing in prototype (view-only for users).

---

## Database Connection

**Supabase PostgreSQL Connection:**
- Standard configuration

**Tables Used:**
- `products` - FULL ACCESS (owned)

---

## API Endpoints Implementation

### GET `/marketplace/products` - List Products

**Purpose:** Browse products with search, filtering, and sorting.

**Authentication:** Requires valid JWT.

**Query Parameters:**
- `q` (optional): Search query (matches name or description)
- `category` (optional): Filter by category (e.g., "apparel", "supplements", "equipment")
- `sort` (optional): Sort order - values: "name", "price_asc", "price_desc", "newest"
- `page` (optional): Page number - default: 0
- `size` (optional): Page size - default: 20, max: 100

**Implementation Strategy:**

1. **Build Query:**
   - Base query (only available products):
     ```sql
     SELECT id, name, category, description, price, image_url, available,
            created_at, updated_at
     FROM products
     WHERE available = TRUE
     ```

2. **Apply Filters:**
   - Search query (case-insensitive, matches name or description):
     ```sql
     AND (LOWER(name) LIKE LOWER(?) OR LOWER(description) LIKE LOWER(?))
     ```
     Use pattern: `%query%`
   - Category filter:
     ```sql
     AND category = ?
     ```

3. **Apply Sorting:**
   - `name`: ORDER BY name ASC
   - `price_asc`: ORDER BY price ASC
   - `price_desc`: ORDER BY price DESC
   - `newest`: ORDER BY created_at DESC (default)

4. **Pagination:**
   - Apply LIMIT and OFFSET

5. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "content": [
         {
           "productId": "uuid",
           "name": "Resistance Bands Set",
           "category": "equipment",
           "description": "Heavy-duty resistance bands for home workouts",
           "price": 29.99,
           "imageUrl": "https://example.com/images/bands.jpg",
           "available": true
         }
       ],
       "totalElements": 45,
       "totalPages": 3,
       "currentPage": 0,
       "pageSize": 20
     }
     ```

**Error Handling:**
- 400: Invalid sort value or page parameters
- 401: Invalid JWT

---

### GET `/marketplace/products/{productId}` - Get Product Details

**Purpose:** Retrieve detailed product information.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `productId` - UUID of the product

**Implementation Strategy:**

1. **Fetch Product:**
   - Query:
     ```sql
     SELECT id, name, category, description, price, image_url, available,
            created_at, updated_at
     FROM products
     WHERE id = ? AND available = TRUE
     ```

2. **Response:**
   - Return 200 OK
   - Body: Full product object

**Kafka Event (Optional for Analytics):**
- Publish `product.viewed` event
- Payload: `{ productId, userId, occurredAt }`

**Error Handling:**
- 401: Invalid JWT
- 404: Product not found or not available

---

### GET `/marketplace/categories` - List Categories

**Purpose:** Get list of all product categories.

**Authentication:** Requires valid JWT.

**Implementation Strategy:**

1. **Query Distinct Categories:**
   - Query:
     ```sql
     SELECT DISTINCT category
     FROM products
     WHERE available = TRUE
     ORDER BY category ASC
     ```

2. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "categories": [
         "apparel",
         "equipment",
         "supplements"
       ]
     }
     ```

**Error Handling:**
- 401: Invalid JWT

---

### POST `/marketplace/products` - Create Product (ADMIN Only)

**Purpose:** Admin creates a new product in the catalog.

**Authentication:** Requires valid JWT with ADMIN role.

**Request Body:**
```json
{
  "name": "Protein Powder",
  "category": "supplements",
  "description": "Whey protein isolate, 25g protein per serving",
  "price": 49.99,
  "imageUrl": "https://example.com/images/protein.jpg"
}
```

**Implementation Strategy:**

1. **Authorization:**
   - Check JWT roles claim for ADMIN role
   - Use Spring Security: `@PreAuthorize("hasRole('ADMIN')")`
   - Return 403 if not admin

2. **Input Validation:**
   - `name`: Not blank, max 255 characters
   - `category`: Not blank, max 100 characters
   - `description`: Optional, max 2000 characters
   - `price`: Positive decimal, 0.01-99999.99
   - `imageUrl`: Optional, valid URL format, max 500 characters
   - Return 400 if validation fails

3. **Insert Product:**
   - Generate UUID for product ID
   - Insert into `products`:
     ```sql
     INSERT INTO products (id, name, category, description, price, image_url,
                          available, created_at, updated_at)
     VALUES (gen_random_uuid(), ?, ?, ?, ?, ?, TRUE,
             CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
     ```

4. **Kafka Event:**
   - Publish `product.changed` event
   - Payload:
     ```json
     {
       "productId": "uuid",
       "operation": "CREATE",
       "actorId": "admin-user-id",
       "occurredAt": "ISO-8601"
     }
     ```

5. **Response:**
   - Return 201 Created
   - Location header: `/marketplace/products/{productId}`
   - Body: Created product object

**Error Handling:**
- 400: Invalid input (negative price, too long name)
- 401: Invalid JWT
- 403: Not authorized (not ADMIN role)
- 500: Database error

---

### PATCH `/marketplace/products/{productId}` - Update Product (ADMIN Only)

**Purpose:** Admin updates an existing product.

**Authentication:** Requires valid JWT with ADMIN role.

**Path Parameter:**
- `productId` - UUID of the product

**Request Body (partial update):**
```json
{
  "name": "Premium Protein Powder",
  "price": 54.99,
  "available": false
}
```

**Implementation Strategy:**

1. **Authorization:**
   - Check for ADMIN role
   - Return 403 if not admin

2. **Input Validation:**
   - Same validation rules as POST
   - Only validate fields that are present

3. **Partial Update:**
   - Update only provided fields:
     ```sql
     UPDATE products
     SET name = COALESCE(?, name),
         category = COALESCE(?, category),
         description = COALESCE(?, description),
         price = COALESCE(?, price),
         image_url = COALESCE(?, image_url),
         available = COALESCE(?, available),
         updated_at = CURRENT_TIMESTAMP
     WHERE id = ?
     ```

4. **Kafka Event:**
   - Publish `product.changed` event with operation=UPDATE

5. **Response:**
   - Return 200 OK
   - Body: Updated product object

**Error Handling:**
- 400: Invalid input
- 401: Invalid JWT
- 403: Not authorized
- 404: Product not found

**Use Case for Available Flag:**
- Set `available = false` to hide product from catalog without deleting

---

### DELETE `/marketplace/products/{productId}` - Delete Product (ADMIN Only)

**Purpose:** Admin removes a product from the catalog.

**Authentication:** Requires valid JWT with ADMIN role.

**Path Parameter:**
- `productId` - UUID of the product

**Implementation Strategy:**

1. **Authorization:**
   - Check for ADMIN role
   - Return 403 if not admin

2. **Soft Delete (Recommended):**
   - Mark as unavailable instead of hard delete:
     ```sql
     UPDATE products
     SET available = FALSE,
         updated_at = CURRENT_TIMESTAMP
     WHERE id = ?
     ```
   - Preserves data for analytics

3. **OR Hard Delete:**
   - Permanent deletion:
     ```sql
     DELETE FROM products WHERE id = ?
     ```

4. **Kafka Event:**
   - Publish `product.changed` event with operation=DELETE

5. **Response:**
   - Return 204 No Content

**Error Handling:**
- 401: Invalid JWT
- 403: Not authorized
- 404: Product not found

---

## Security Configuration

**Role-Based Access Control:**

- **GET endpoints:** All authenticated users (USER, TRAINER, ADMIN)
- **POST, PATCH, DELETE:** ADMIN only

**Spring Security Example:**
```java
@RestController
@RequestMapping("/marketplace/products")
public class ProductController {

    @GetMapping
    public ResponseEntity<?> listProducts(...) { }  // All roles

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createProduct(...) { }  // ADMIN only

    @PatchMapping("/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateProduct(...) { }  // ADMIN only

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProduct(...) { }  // ADMIN only
}
```

---

## Database Indexes

```sql
-- Index for category filtering (most common)
CREATE INDEX idx_products_category ON products(category);

-- Index for name search
CREATE INDEX idx_products_name ON products(name);

-- Index for available products (WHERE available = TRUE is common)
CREATE INDEX idx_products_available ON products(available) WHERE available = TRUE;
```

Already defined in architecture.md section 4.1.

---

## Kafka Events Published

### Topic: `product.viewed`
- Published on GET /marketplace/products/{productId}
- For analytics
- Payload: `{ productId, userId, occurredAt }`

### Topic: `product.changed`
- Published on POST, PATCH, DELETE
- For audit trail and analytics
- Payload:
  ```json
  {
    "productId": "uuid",
    "operation": "CREATE|UPDATE|DELETE",
    "actorId": "admin-user-id",
    "occurredAt": "ISO-8601"
  }
  ```

---

## Product Categories

**Suggested Categories (seed data):**
- `apparel` - Workout clothes, shoes
- `equipment` - Weights, bands, mats
- `supplements` - Protein, vitamins, pre-workout
- `accessories` - Water bottles, gym bags, towels

**Category Management:**
- For prototype: Free text category field
- Future: Separate `categories` table with enum

---

## Image Management

**For Prototype:**
- Store image URLs (external hosting)
- Example: Use Imgur, Cloudinary, or S3 pre-signed URLs
- Validate URL format but don't upload files

**Future Enhancement:**
- Image upload endpoint
- Store in S3 or similar
- Generate thumbnails
- CDN delivery

---

## Payments (Excluded from Prototype)

**Current State:**
- Products are view-only
- No checkout or cart functionality
- No payment processing

**API Design for Future:**
- POST `/marketplace/cart` - Add to cart
- GET `/marketplace/cart` - View cart
- POST `/marketplace/checkout` - Process payment
- Return 501 Not Implemented if these endpoints are called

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
SERVER_PORT=8088
SPRING_APPLICATION_NAME=marketplace-service
```

---

## Testing Strategy

**Unit Tests:**
- Test product filtering and search
- Test authorization (ADMIN-only operations)
- Test pagination and sorting
- Mock repository and Kafka

**Integration Tests:**
- Use Testcontainers for PostgreSQL
- Test product CRUD (admin user)
- Test authorization (non-admin can't create/update/delete)
- Test search and category filtering
- Verify Kafka events published
- Test available flag filtering

**Test Data:**
- Seed database with sample products across categories
- Test edge cases: long names, high prices, missing image URLs

---

## Startup Checklist

1. Ensure `products` table exists with indexes
2. Seed database with initial product catalog (optional)
3. Configure JWT public key
4. Test database connection
5. Test Kafka producer
6. Verify ADMIN-only operations are secured
7. Test product browse, search, and filtering
8. Test admin CRUD operations
9. Verify non-admin users can't create/update/delete products
