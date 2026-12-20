# ElectroHub — Electronics Store (projectt)

Final project: a full web shop for consumer electronics built with **Spring Boot 4, JdbcTemplate, Thymeleaf and PostgreSQL**.

It merges the two semester projects:

* **projectt** (console app): the domain model (`Product`, `Smartphone`, `Laptop`, `Television`, `Discountable`, `Deliverable`, `Warranty`, `Customer`, `Order`, `CardPayment`), business rules (discount limits, stock, delivery queue, order approval queue, refunds), `products.txt` import and statistics.
* **demo** (Spring Boot practice): layered architecture with controllers, services, repositories, constructor injection and Thymeleaf templates.

GitHub repository: https://github.com/aiperishabdanalieva-bit/projectt

## Domain

The store sells three kinds of products: **smartphones, laptops and televisions**.

* **Customer flow:** browse the catalog (search, filters by category, brand, price and availability, sorting), open a product page, add products to the cart, register with name, phone and password, sign in (phone or customer ID + password), choose pickup or home delivery, pay by card, follow orders and cancel an order while it waits for approval.
* **Admin flow (manager):** dashboard with revenue and statistics; approve or reject paid orders (FIFO queue, rejection refunds and returns goods to stock); add, edit and delete products; upload product photos; discounts (max 10% phones, 15% laptops, 25% TVs); restock; change status; accept new deliveries (FIFO queue of `ACCEPTANCE` products); customers and their orders; import and export products in the `products.txt` format.

Product lifecycle: `ACCEPTANCE → IN_STOCK ⇄ OUT_OF_STOCK`, or `DISCONTINUED`.
Order lifecycle: `PAID_WAITING_APPROVAL → COMPLETED | REJECTED | CANCELLED`.

## How to build and run

Requirements: **JDK 17+**, **Maven 3.9+** and **PostgreSQL** (tested with PostgreSQL 18).

1. Create the database (in psql or pgAdmin):

   ```sql
   CREATE DATABASE projectt_store;
   ```

2. Copy `local.properties.example` to `local.properties` (next to `pom.xml`) and write your postgres password there.
   The file is in `.gitignore`, so the password never goes to GitHub.
   Instead of the file you can set the environment variable `DB_PASSWORD`.
3. Start the application:

```bash
mvn spring-boot:run
```

Then open:

| What | URL |
|---|---|
| Store (customer UI) | http://localhost:8080 |
| Admin panel | Sign in on the normal sign-in page with login `admin`, password `admin123` |
| REST API | http://localhost:8080/api/products |

Demo customers: `+996 555 111222` (CUST-1) and `+996 700 333444` (CUST-2), password `demo123` for both.

### Logins and passwords

* **Customers** register with name, phone and password (6–64 characters) and sign in with their phone (or customer ID) and password.
  The password is kept in the column `customers.password` (plain text, to keep this student project simple;
  a real shop would store only a hash). A wrong phone and a wrong password give the same message.
* **Manager (admin panel)** signs in on the same page `/login` with `store.admin.username` / `store.admin.password`
  (class `AdminAccount`) and is taken to `/admin`. Only then the header shows an "Admin panel" link;
  guests and customers never see it and are sent to `/login` if they open `/admin`. Change the defaults in `local.properties`
  (it is not in git), for example `store.admin.username=manager` and `store.admin.password=<long secret>`.

Run the tests with `mvn test` (they use a separate in-memory database).

### Database

* **PostgreSQL** (default): `jdbc:postgresql://localhost:5432/projectt_store`, user `postgres`, settings in `application.properties`.
  Tables are created and filled with demo data automatically on the first start.
  To reset the store: `DROP DATABASE projectt_store; CREATE DATABASE projectt_store;` and restart.
* **H2** (optional, no installation): `mvn spring-boot:run -Dspring-boot.run.profiles=h2` keeps data in `./data` (`application-h2.properties`).
* **Tests** (`mvn test`) use their own in-memory H2 database and never touch PostgreSQL.

### Delivery

* **Pickup** from the store is free.
* **Home delivery** anywhere in Kyrgyzstan: the customer chooses a region (enum `DeliveryRegion`).
  `shipping = sum of calculateShippingCost() of the products x region coefficient`
  (phone $5, laptop $10, TV $15/25/40 by diagonal; Bishkek x1.0, Chui x1.2, Issyk-Kul x1.5, Talas x1.6,
  Naryn x1.7, Osh city x1.6, Osh region x1.8, Jalal-Abad x1.8, Batken x2.0).
  The region is saved at the start of the delivery address, e.g. `Osh region, Lenin st 5`.
* Product prices on the site are the prices after discount without delivery; delivery is added once, at checkout.

### Product photos

In the admin panel (Add product / Edit product) choose a JPG, PNG, WebP or GIF file up to 5 MB.
The file is checked by its content, saved into `./uploads/products/` (folder set by `store.upload-dir`) and served at `/uploads/products/...`.
Replacing or removing a photo, or deleting the product, also deletes the old file.
Products without a photo show a drawn picture. The `uploads` folder is not in git.

`schema.sql` (tables) and `data.sql` (seed data) run on every start; both are idempotent (`CREATE TABLE IF NOT EXISTS`, `INSERT ... ON CONFLICT DO NOTHING`).

## Architecture

```
controller/web    Thymeleaf controllers of the store     (@Controller)
controller/admin  Thymeleaf controllers of the admin panel (@Controller)
controller/api    REST controllers + JSON error handler   (@RestController, @RestControllerAdvice)
service           business logic, validation, transactions (@Service)
repository        interfaces + JdbcTemplate implementations (@Repository)
model             domain classes (OOP)
dto               forms, filters and API request/response records
exception         custom exceptions
config            interceptors for admin / customer pages
```

* **IoC / DI:** every dependency is injected through the constructor; controllers know only services, services know only repository **interfaces**.
* **Persistence:** `ProductRepository`, `CustomerRepository` and `OrderRepository` are interfaces; the `Jdbc*Repository` classes implement CRUD with `JdbcTemplate`.
* **Transactions:** order creation, cancellation and rejection change stock and orders in one `@Transactional` method.
* **Patterns:** Repository, Factory Method (`ProductFactory` builds the right `Product` subclass), DTO, Front Controller / MVC, Interceptor, Template Method (abstract `Product` with abstract `calculateTotalCost()` and `getKeySpecs()`).
* **Exceptions:** `StoreException` → `NotFoundException` (`Product/Customer/OrderNotFoundException`), `DuplicateProductException`, `DuplicateCustomerException`, `InsufficientStockException`, `InvalidOrderStateException`, `BusinessRuleException`. The REST API maps them to 404 / 409 / 400 JSON; web pages show a message.

### OOP in the domain model

* **Encapsulation:** private fields, validating setters (`Product.setPrice`, `Customer.setPhone`, `CardPayment.setCardNumber`, ...).
* **Inheritance and polymorphism:** `Smartphone`, `Laptop`, `Television` extend abstract `Product` and override `getMaxDiscount()`, `calculateShippingCost()`, `calculateTotalCost()`, `getKeySpecs()`.
* **Interfaces:** `Discountable`, `Deliverable`, `Comparable<Product>`.
* **Composition:** `Product` has a `Warranty`; `Order` has `OrderItem`s.
* **Standard Object methods:** `equals`, `hashCode` and `toString` in `Product`, `Customer`, `Order`, `OrderItem`, `Warranty`.

### Relationships (RDBMS)

| Relation | Tables |
|---|---|
| Customer **1:N** Order | `orders.customer_id → customers.id` |
| Order **N:M** Product | join table `order_items (order_id, product_id, quantity, unit_price)` |
| Product **1:1** Smartphone / Laptop / Television | `smartphones.product_id → products.id` (class table inheritance) |

## Endpoints

### Customer UI (HTML)

| Method | Path | Description |
|---|---|---|
| GET | `/` | Home page: hero, categories, deals, new arrivals, brands |
| GET | `/catalog?category=&brand=&q=&minPrice=&maxPrice=&inStock=&deals=&sort=` | Catalog with filters and sorting |
| GET | `/product/{id}` | Product page |
| GET | `/cart` | Cart |
| POST | `/cart/add`, `/cart/update`, `/cart/remove/{id}`, `/cart/clear` | Change the cart |
| GET / POST | `/checkout` | Delivery and card payment (customer login required) |
| GET / POST | `/login` (`login`, `password`), POST `/register` (`name`, `phone`, `password`, `confirmPassword`), POST `/logout` | Customer sign in, registration and sign out |
| GET | `/account/orders`, `/account/orders/{id}` | My orders, order details |
| POST | `/account/orders/{id}/cancel` | Cancel own order (refund) |

### Admin panel (HTML, login and password protected)

| Method | Path | Description |
|---|---|---|
| POST | `/admin/logout` | Manager sign out (sign in is the common `/login`) |
| GET | `/admin` | Dashboard |
| GET | `/admin/products?category=&status=&q=&sort=` | Product list |
| GET / POST | `/admin/products/new`, `/admin/products` | Create a product |
| GET / POST | `/admin/products/{id}/edit`, `/admin/products/{id}` | Edit a product (multipart: `imageFile` photo, `removeImage`) |
| POST | `/admin/products/{id}/discount`, `/restock`, `/status`, `/delete` | Quick actions |
| POST | `/admin/products/import` | Import a `products.txt` file |
| GET | `/admin/products/export?sort=` | Download products as `sorted_products.txt` |
| GET | `/admin/deliveries` | Delivery queue |
| POST | `/admin/deliveries/next`, `/admin/deliveries/{id}/accept` | Accept deliveries |
| GET | `/admin/orders?status=`, `/admin/orders/{id}` | Orders |
| POST | `/admin/orders/next?accept=true/false`, `/admin/orders/{id}/approve`, `/admin/orders/{id}/reject` | Process orders |
| GET | `/admin/customers`, `/admin/customers/{id}` | Customers and their orders |
| GET | `/uploads/products/{file}` | Uploaded product photos |

### REST API (JSON)

**Access:** reading the catalog (`GET /api/products`, `GET /api/products/{id}`, `GET /api/products/brands`) is open to everyone.
Every other `/api` request needs the manager to be signed in (sign in as `admin` on `/login`, the same session cookie is used);
otherwise the answer is `401 {"message":"Sign in as the manager first"}`. The check is in `config/ApiAuthInterceptor`.
Customers place and cancel their orders on the website.

| Method | Path | Description |
|---|---|---|
| GET | `/api/products?category=&brand=&q=&minPrice=&maxPrice=&inStock=&deals=&sort=` | Search products |
| GET | `/api/products/{id}` | One product |
| POST | `/api/products` | Create a product (`ProductForm` JSON) → 201 |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product → 204 (409 if it was ordered) |
| PATCH | `/api/products/{id}/discount` | `{"percent": 10}` |
| PATCH | `/api/products/{id}/status` | `{"status": "DISCONTINUED"}` |
| POST | `/api/products/{id}/restock` | `{"amount": 5}` |
| GET | `/api/products/deliveries` | Delivery queue |
| POST | `/api/products/deliveries/next`, `/api/products/{id}/accept` | Accept deliveries |
| GET | `/api/products/brands`, `/api/products/stats` | Brands, price statistics per category |
| GET | `/api/customers`, `/api/customers/{id}`, `/api/customers/{id}/orders` | Customers |
| POST | `/api/customers` | Register `{"name": "...", "phone": "...", "password": "..."}` → 201 |
| GET | `/api/orders?status=`, `/api/orders/{id}`, `/api/orders/queue` | Orders |
| POST | `/api/orders` | Place an order (see below) → 201 |
| POST | `/api/orders/{id}/approve`, `/api/orders/{id}/reject`, `/api/orders/queue/next?accept=` | Manager decisions |
| POST | `/api/orders/{id}/cancel?customerId=` | Customer cancels |

Example order:

```json
POST /api/orders
{
  "customerId": 1,
  "items": { "SKU-1001": 1, "SKU-3003": 1 },
  "deliveryOption": "HOME_DELIVERY",
  "region": "BISHKEK",
  "deliveryAddress": "Chui ave 1",
  "cardNumber": "4111 1111 1111 1111",
  "cardHolder": "Aigerim Demo",
  "expiryDate": "12/29"
}
```

Errors are returned as JSON: `{"status":409,"error":"Conflict","message":"Not enough ROG Strix G16: wanted 99, in stock 3", ...}`.

## Demo scenario for the defense

1. **Customer:** open the store → Laptops → ROG Strix G16 → add 2 to the cart → Checkout → sign in as `+996 555 111222` / `demo123` → Home delivery → pay with `4111 1111 1111 1111`, `12/29` → the order page shows “Paid, waiting for approval”.
2. **Admin:** `/admin` → the dashboard shows the order in the queue → Approve (or Reject → stock returns) → Products → add a TV with status Acceptance → Delivery queue → Accept → it appears in the store.
3. **Rules:** try a 40% discount on a TV (max 25%), buying more than in stock, deleting a product that was ordered: each is refused with a clear message.
