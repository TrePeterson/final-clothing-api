-- Run against an existing Final Clothing store. Repeated runs preserve stock,
-- prices and any other edits to existing pieces.
USE clothingstore;
START TRANSACTION;

-- Serialize simultaneous imports before checking which styles are in the catalog.
SELECT category_id FROM categories WHERE category_id IN (1, 3) ORDER BY category_id FOR UPDATE;

INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory)
WITH capsule (name, price, category_id, description, image_url, stock, featured, subcategory) AS (
    SELECT 'Final Flash Graphic Tee', 38.00, 1, 'Vegeta charges a gold Final Flash across a washed-black cotton tee. A roomy cut gives the screenprint space to land.', 'final-flash-tee.webp', 36, 1, 'Black'
    UNION ALL SELECT 'Potara Fusion Hoodie', 78.00, 1, 'A pair of Potara earrings is embroidered in gold on royal-blue fleece. Ribbed cuffs and a kangaroo pocket finish the pullover.', 'potara-fusion-hoodie.webp', 24, 1, 'Royal Blue'
    UNION ALL SELECT 'Capsule Courier Jacket', 96.00, 1, 'A capsule tech patch marks this navy utility jacket. The short-cut shell layers over a tee for late-night deliveries.', 'capsule-courier-jacket.webp', 20, 1, 'Navy'
    UNION ALL SELECT 'Shenron High-Tops', 112.00, 3, 'An emerald dragon coils along these high-tops. Gold details trace the scales and pick up the light with every step.', 'shenron-high-tops.webp', 28, 1, 'Green'
)
SELECT capsule.* FROM capsule
WHERE NOT EXISTS (
    SELECT 1 FROM products AS existing
    WHERE existing.image_url = capsule.image_url OR existing.name = capsule.name
);

COMMIT;
