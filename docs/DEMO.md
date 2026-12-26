# Demo and code walkthrough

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

## Two fixes you can explain

1. **Some clothes disappeared from search.** The service was always applying a featured-only filter. Run `GET /products` and point out a non-featured item in the result. With the Final Fashion seed, the response includes 60 products across the three categories.
2. **An admin’s stock edit disappeared after refresh.** The update method copied the other fields and skipped stock. The fix copies stock onto the existing entity. In Insomnia, show the update, the separate GET that reads it back, and the final request that restores the original item.

## Future versions, in priority order

1. **Order history** — add an authenticated read endpoint and a purchase-history page. Use the order’s saved prices.
2. **Inventory by size and color** — track each variant’s stock and carry its ID through the bag and order lines.
3. **Favorites** — relate a shopper to saved products and display them in a saved-items view.

These are discussion ideas for your group. The live board has a tracking issue for each.

