# Final Clothing API

Final Clothing is a streetwear shop inspired by Vegeta’s Final Flash and the royal blue, orange and Potara gold of the Potara Fusion Ledger. Its sixteen-piece anime collection includes graphic tees, sneakers, beanies, gloves, socks and a Death Note notebook. Customers can browse 72 seeded products across Tops, Bottoms, Shoes and Accessories, save a shipping address, and check out. This repository contains the Spring Boot API, MySQL schema and API test collection.

[Storefront and its source](https://github.com/TrePeterson/final-clothing-storefront) · [Project board](https://github.com/users/TrePeterson/projects/1/views/2) · [Ten-minute demo and code walkthrough](docs/DEMO.md)

![Final Clothing storefront](docs/storefront.jpg)

## Run the API

Use Java 17 and MySQL 8. The Maven wrapper is included. On Windows with MySQL Server installed, these commands start a separate local demo database and then the API. Run them from the API project root in the same PowerShell window. Set `JAVA_HOME` to your JDK 17 folder if the wrapper asks for Java.

```powershell
.\scripts\Start-DemoDatabase.ps1
$env:SERVER_PORT = '18080'
.\mvnw.cmd spring-boot:run
```

The demo database keeps its own data under the current Windows user's LocalAppData and listens on port 13327. The script reuses it on later runs. Open [Swagger UI](http://localhost:18080/swagger-ui/index.html) or [the product list](http://localhost:18080/products).

**Using an existing database in IntelliJ.** Open the folder containing `pom.xml` and run `org.yearup.ECommerceApplication`. Set `DB_NAME=clothingstore`, `DB_USERNAME` and `DB_PASSWORD` in the run configuration. `DB_PORT` defaults to 3306 and the API defaults to 8080. The [Final Clothing seed SQL](database/create_database_final_clothing.sql) drops and recreates the named database. Use it only for a disposable database you intend to initialize. A new signing key is generated each time the API starts unless you supply a persistent `JWT_SECRET`.

**Upgrading an existing clothing store.** Run [update_final_clothing_catalog.sql](database/update_final_clothing_catalog.sql) against the existing clothingstore schema to add the Accessories category and any missing anime pieces. It preserves existing stock, carts and orders when rerun. The demo database launcher applies it automatically.

## Open the storefront

Open the [storefront repository](https://github.com/TrePeterson/final-clothing-storefront) in a second IntelliJ window. From its root, `python -m http.server 5500 --bind 127.0.0.1` serves the site. Open [the shop using the demo API](http://127.0.0.1:5500/?apiPort=18080). With the API on 8080, open [the regular storefront](http://127.0.0.1:5500/).

Public registration creates a customer account. The supplied classroom database has a seeded `admin` account with password `password` for catalog administration. These are application demo credentials. Checkout records an order in MySQL and does not process cards.

![Shopping bag and checkout](docs/checkout.jpg)

## What the API does

| Area | Routes | Access |
| --- | --- | --- |
| Accounts | `POST /register`, `POST /login` | Public |
| Catalog | `GET /categories`, `/categories/{id}`, `/categories/{id}/products`, `/products`, `/products/{id}` | Public |
| Catalog changes | `POST` to categories or products, `PUT` or `DELETE` by ID | Administrator |
| Bag | `GET /cart`, `POST` or `PUT /cart/products/{id}`, `DELETE /cart` | Current shopper |
| Profile and checkout | `GET /profile`, `PUT /profile`, `POST /orders` | Current shopper |

For example, `GET /products?cat=1&minPrice=20&maxPrice=60` filters tops by an inclusive price range. `subCategory` supports the clothing store’s color filter. Login returns a token. Protected requests send `Authorization: Bearer <token>`.

## Follow a purchase

```mermaid
flowchart LR
    V["Storefront bag"] -->|"POST /orders"| C["OrdersController"]
    C -->|"signed-in shopper ID"| S["OrderService"]
    S -->|"load cart, profile and stock"| R["JPA repositories"]
    R <--> DB[(MySQL)]
    S -->|"saved receipt"| C
    C -->|"201 Created"| V
```

One detail worth showing in [OrderService.java](src/main/java/org/yearup/service/OrderService.java) is what happens after the service locks a product and checks its available quantity.

```java
order.addItem(product, row.getQuantity());
product.setStock(product.getStock() - row.getQuantity());
```

The first line captures the price at checkout. The second reserves those units for the completed order. The surrounding `@Transactional` method saves the receipt and clears the cart together. If a second item sells out, the transaction rolls back the first item's stock change and the shopper keeps their bag.

## Verify it

Verified against a dedicated MySQL 8 demo database. All 11 Java tests and all 142 assertions across 55 Insomnia requests passed. The desktop browser check placed a sample order and confirmed that the bag stayed empty after signing back in. A 390-pixel mobile viewport check verified the catalog fit the screen.

- Run `.\mvnw.cmd test` on Windows or `./mvnw test` on macOS/Linux. The Java tests use an in-memory test database. They cover inclusive filters, stock edits, independent carts, concurrent additions, receipt prices and checkout rollback.
- Import [Final-Clothing-Insomnia.yaml](docs/Final-Clothing-Insomnia.yaml) into Insomnia using **File** import. Set the collection environment's `baseUrl` to the API address. Run folders **0 through 5 in order** against a disposable seeded store. Setup creates a fresh shopper. The suite updates and restores a product and places an order.
- For the presentation, use the [walkthrough](docs/DEMO.md) to connect the storefront, HTTP requests and Java classes. The [board](https://github.com/users/TrePeterson/projects/1/views/2) tracks the two required bug fixes, delivered features and ranked follow-up ideas.

