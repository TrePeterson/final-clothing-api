# Demo and code walkthrough

## Start here this week

Practice the same purchase each time. The button you press, the API request, the Java method and the receipt in MySQL are all parts of that one story.

| Tool | What to point at | How to explain it |
| --- | --- | --- |
| Storefront | Add the Final Flash Graphic Tee to the bag | “This is what the shopper sees.” |
| Insomnia | Send `GET http://localhost:8080/products` | “Here’s the same catalog as data. The page turns this JSON into product cards.” |
| IntelliJ | Press **Ctrl + Shift + N**, type **ProductService.java**, then open **OrderService.java** | “The Java code decides which products match a search and what happens when I place an order.” |
| MySQL Workbench | Look at one order and its line items | “The order is the receipt. Each line says which item I bought, its quantity and its price at checkout.” |
| Swagger UI | Open `http://localhost:8080/swagger-ui/index.html` if your class uses Swagger | “This lists the API routes and the inputs they accept.” The assignment asks you to demonstrate requests in Insomnia. |

**Three short offline practice rounds**

1. **First round, 10 minutes.** Open the storefront project’s `index.html` using **Open in Browser**. On your normal local setup the API is on port 8080. Browse the Anime Drop carousel, add a tee and explain the difference between the page and the JSON from Insomnia. If a request fails, write down the URL, status and error.
2. **Second round, 15 minutes.** Find the two methods in the bug reports below, then buy the tee with a demo shipping address. Write down the order number. Run the read-only query below and find that receipt. If you use the separate port-18080 demo instead, its matching MySQL connection uses port 13327.
3. **Final round, 10 minutes.** Set a timer. Use the class demo outline below and speak from the screen. Afterward, pick the one part you lost track of. One short practice question about that part is enough for another chat.

**Find your receipt in MySQL Workbench.** In the connection used by your API, replace `123` with the order number shown at checkout. Each result row is one product on that order.

```sql
SELECT o.order_id, p.name AS product, li.quantity, li.sales_price AS unit_price
FROM clothingstore.orders AS o
JOIN clothingstore.order_line_items AS li ON li.order_id = o.order_id
JOIN clothingstore.products AS p ON p.product_id = li.product_id
WHERE o.order_id = 123;
```

## Learn one purchase first

Open the storefront and add an item. In the browser’s Network tab, select the request to `/cart/products/{id}`. Find the matching handler in [ShoppingCartController](../src/main/java/org/yearup/controllers/ShoppingCartController.java). Notice that the product ID comes from the URL and the shopper comes from the signed-in identity. Follow the service call into [ShoppingCartService](../src/main/java/org/yearup/service/ShoppingCartService.java), where the quantity and stock are checked.

Next, save a shipping address and place the order. Open [OrderService.checkout](../src/main/java/org/yearup/service/OrderService.java). Read the method in order and find the four moments where it checks the bag, gets shipping details, creates receipt lines, and clears the bag. In [CartCheckoutTest](../src/test/java/org/yearup/service/CartCheckoutTest.java), read `shortageOnALaterItemRollsBackTheWholeOrder` to see what the shopper keeps if the order cannot be filled.

## Ten-minute class demo

| Time | What to do | What to say in your own words |
| --- | --- | --- |
| 0–1 min | Open the home page and point to the Final Fashion banner. | “I called it Final Clothing because I wanted that blue-and-gold Final Flash feel. Let me actually buy something so you can see how the site and the API work together.” |
| 1–3 min | Choose Shop all clothing, filter by category and price, then open a product. | “The page asks the API what matches. One bug I fixed was that the original search hid anything that wasn't featured. Now a regular item shows up too.” |
| 3–5 min | Sign in, add a piece twice, open the bag, and save a demo shipping address. | “I added the same thing twice and now the quantity is two. If I refresh, it stays because my bag is saved under my account.” |
| 5–6 min | Place the order, point to the receipt, and reopen the bag. | “Now I’ve got an order number. The price I paid is saved on the receipt, and the bag is empty.” |
| 6–8 min | In Insomnia, show a catalog GET, log in, then show GET /cart for that shopper. Use a saved test result to show an admin-only category change. | “Same API, different client. The GET is public. For the bag, my token tells the API whose items to load.” |
| 8–9 min | Open `OrderService.checkout` and point to `@Transactional`. | “Say I have two things in my bag and one sells out. I want to keep my bag and have the stock for that first item stay where it was. That’s what this transaction gives me.” |
| 9–10 min | Show the board and take questions. | “The next feature I’d add is order history so you can come back and see that receipt later.” |

## The two required bug reports

Both fixes are in [ProductService.java](../src/main/java/org/yearup/service/ProductService.java). In IntelliJ press **Ctrl + F** to find the method. The checks are in [CatalogServiceTest.java](../src/test/java/org/yearup/service/CatalogServiceTest.java).

| Closed issue | What went wrong | What changed and how to show it |
| --- | --- | --- |
| [#1 — Search leaves products out](https://github.com/TrePeterson/final-clothing-api/issues/1) | `search` always filtered for featured products. Ordinary products disappeared even with no filters selected. | Removed the unconditional featured filter. In Insomnia run `GET /products` and find an item with `"featured": false`. The regression test also combines category, min price, max price and color. |
| [#2 — Product edits don't fully save](https://github.com/TrePeterson/final-clothing-api/issues/2) | An admin could change the stock and get a successful response, but a new GET still showed the old quantity. The update method skipped the stock field. | In `update`, point to `existing.setStock(product.getStock());`. In the collection’s Phase 2 folder, show the admin PUT and the following GET. The regression test reads back the original product row and checks its stock. Use the demo database for practice writes and finish the restore request. |

**A line to remember:** “The first bug was about what came out of the database. The second was about what actually got saved.”

## Completion and hand-in

The required category endpoints, both product bug fixes and tests are in the API repo. Cart, profile and checkout cover the three optional phases. The [README](../README.md) has screenshots, a request-flow diagram and an explained code example. The [public board](https://github.com/users/TrePeterson/projects/1/views/2) tracks the work. Hand in the [API repo](https://github.com/TrePeterson/final-clothing-api), [storefront repo](https://github.com/TrePeterson/final-clothing-storefront) and board through your instructor’s submission channel. The personal steps are to rehearse, present, discuss a future feature with a peer or instructor and submit the links.

## Future versions, in priority order

1. **Order history** — add an authenticated read endpoint and a purchase-history page. Use the order’s saved prices.
2. **Inventory by size and color** — track each variant’s stock and carry its ID through the bag and order lines.
3. **Favorites** — relate a shopper to saved products and display them in a saved-items view.

These are discussion ideas for your group. The live board has a tracking issue for each.

