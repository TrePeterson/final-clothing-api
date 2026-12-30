-- Run against an existing Final Clothing store. Repeated runs preserve stock,
-- prices and any other edits to existing pieces.
USE clothingstore;
START TRANSACTION;

-- Serialize simultaneous imports before checking which styles are in the catalog.
SELECT category_id FROM categories WHERE category_id IN (1, 3) ORDER BY category_id FOR UPDATE;

INSERT INTO categories (name, description)
SELECT 'Accessories', 'Beanies, gloves, socks and collectibles.'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Accessories');

SET @accessories_id = (SELECT MIN(category_id) FROM categories WHERE name = 'Accessories');

INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory)
WITH capsule (name, price, category_id, description, image_url, stock, featured, subcategory) AS (
    SELECT 'Final Flash Graphic Tee', 38.00, 1, 'Vegeta charges a gold Final Flash across a washed-black cotton tee. A roomy cut gives the screenprint space to land.', 'final-flash-tee.webp', 36, 1, 'Black'
    UNION ALL SELECT 'Potara Fusion Hoodie', 78.00, 1, 'A pair of Potara earrings is embroidered in gold on royal-blue fleece. Ribbed cuffs and a kangaroo pocket finish the pullover.', 'potara-fusion-hoodie.webp', 24, 1, 'Royal Blue'
    UNION ALL SELECT 'Capsule Courier Jacket', 96.00, 1, 'A capsule tech patch marks this navy utility jacket. The short-cut shell layers over a tee for late-night deliveries.', 'capsule-courier-jacket.webp', 20, 1, 'Navy'
    UNION ALL SELECT 'Shenron High-Tops', 112.00, 3, 'An emerald dragon coils along these high-tops. Gold details trace the scales and pick up the light with every step.', 'shenron-high-tops.webp', 28, 1, 'Green'
    UNION ALL SELECT 'Majin Beanie', 24.00, @accessories_id, 'A clean, ribbed beanie featuring the Majin "M" emblem. Warm, comfortable, and perfect for everyday wear.', 'majin-beanie.webp', 48, 1, 'Black'
    UNION ALL SELECT 'Shinobi Gloves', 28.00, @accessories_id, 'Tactical knit gloves with the Hidden Leaf symbol. Keep your hands warm with a sleek, anime-inspired look.', 'shinobi-gloves.webp', 40, 1, 'Black'
    UNION ALL SELECT 'Saiyan Crew Socks (3-Pack)', 18.00, @accessories_id, 'A 3-pack of premium crew socks featuring Goku''s silhouette. Soft, breathable, and built for all-day comfort.', 'saiyan-crew-socks.webp', 72, 1, 'Multi'
    UNION ALL SELECT 'Gojo Satoru Tee', 36.00, 1, 'A premium graphic tee of Gojo Satoru. Features a bold, clean manga-style design with Japanese text.', 'gojo-satoru-tee.webp', 36, 1, 'Black'
    UNION ALL SELECT 'Akatsuki Cloud Tee', 34.00, 1, 'A crisp white tee inspired by the Akatsuki. Features the iconic red cloud with a modern graphic design.', 'akatsuki-cloud-tee.webp', 38, 1, 'White'
    UNION ALL SELECT 'Majin Vegeta Tee', 36.00, 1, 'A bold Majin Vegeta graphic tee. Features Vegeta''s intense transformation with a clean, high-contrast design.', 'majin-vegeta-tee.webp', 36, 1, 'Black'
    UNION ALL SELECT 'Claws of Calamity Gloves', 32.00, @accessories_id, 'Training gloves inspired by Yuji Itadori''s Claws of Calamity. A rugged, aggressive look built for training or everyday wear.', 'claws-of-calamity-gloves.webp', 38, 1, 'Black/Red'
    UNION ALL SELECT 'Majin Crew Socks', 16.00, @accessories_id, 'Crew socks featuring the Majin "M" with a purple flame design. Soft, stretchy, and perfect to match your fit.', 'majin-crew-socks.webp', 60, 1, 'Black/Purple'
    UNION ALL SELECT 'Death Note Tee', 36.00, 1, 'A bold Death Note graphic tee featuring Ryuk and Light. A must-have for fans of the series.', 'death-note-tee.webp', 40, 1, 'Black'
    UNION ALL SELECT 'L Tee', 36.00, 1, 'A clean manga-style tee featuring L, the world''s greatest detective. Minimal, iconic, and timeless.', 'l-tee.webp', 46, 1, 'White'
    UNION ALL SELECT 'Death Note Beanie', 24.00, @accessories_id, 'A sleek black beanie with the classic Death Note logo. Warm, stylish, and perfect for everyday wear.', 'death-note-beanie.webp', 52, 1, 'Black'
    UNION ALL SELECT 'Death Note Notebook', 20.00, @accessories_id, 'A replica-style Death Note notebook. A clean collector''s piece for any fan of the series.', 'death-note-notebook.webp', 35, 1, 'Black'
)
SELECT capsule.* FROM capsule
WHERE NOT EXISTS (
    SELECT 1 FROM products AS existing
    WHERE existing.image_url = capsule.image_url OR existing.name = capsule.name
);

COMMIT;
