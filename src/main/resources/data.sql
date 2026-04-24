-- ============================================================
-- Lumière Restaurant — Seed Data
-- Default staff accounts + sample tables + categories
-- Passwords are BCrypt encoded ($2a$10$):
--   admin123   → $2a$10$xhT9i9SN/1rdruiq9/1Y7O/sIn0i.F/6UlhbpgJF4yhXz6ZHnA1bq

-- NULL waiter_called degerlerini duzelt (eski satırlar icin)
UPDATE restaurant_tables SET waiter_called = false WHERE waiter_called IS NULL;

-- orders_status_check kısıtını PAID içerecek şekilde güncelle
-- (PAID sonradan eklenen bir enum değeri olduğu için eski kısıt bunu kapsamıyor)
ALTER TABLE orders DROP CONSTRAINT IF EXISTS orders_status_check;
ALTER TABLE orders ADD CONSTRAINT orders_status_check
  CHECK (status IN ('PENDING','PREPARING','READY','SERVED','PAID','CANCELLED'));
--   kitchen123 → $2a$10$Ruq8ent5FA2.VW64vBzkne3OivxidAn9WzghhMcxuKS3Ua74w9YMC
--   waiter123  → $2a$10$4z/65YmvAjhuy1Pn1ZhQceByRB8tlvs3iudUH2SxdFSFlnmYqDgra
-- ============================================================

-- Default staff users
INSERT INTO users (id, name, email, password_hash, role, is_active, created_at, updated_at)
VALUES
  (gen_random_uuid(), 'Admin User',    'admin@lumiere.com',   '$2a$10$xhT9i9SN/1rdruiq9/1Y7O/sIn0i.F/6UlhbpgJF4yhXz6ZHnA1bq', 'ADMIN',   true, now(), now()),
  (gen_random_uuid(), 'Kitchen Staff', 'kitchen@lumiere.com', '$2a$10$Ruq8ent5FA2.VW64vBzkne3OivxidAn9WzghhMcxuKS3Ua74w9YMC', 'KITCHEN', true, now(), now()),
  (gen_random_uuid(), 'Waiter Staff',  'waiter@lumiere.com',  '$2a$10$4z/65YmvAjhuy1Pn1ZhQceByRB8tlvs3iudUH2SxdFSFlnmYqDgra', 'WAITER',  true, now(), now())
ON CONFLICT (email) DO NOTHING;

-- Restaurant tables (1–8)
INSERT INTO restaurant_tables (id, table_number, status, capacity, created_at, updated_at)
VALUES
  (gen_random_uuid(), 1, 'EMPTY', 2, now(), now()),
  (gen_random_uuid(), 2, 'EMPTY', 4, now(), now()),
  (gen_random_uuid(), 3, 'EMPTY', 4, now(), now()),
  (gen_random_uuid(), 4, 'EMPTY', 6, now(), now()),
  (gen_random_uuid(), 5, 'EMPTY', 4, now(), now()),
  (gen_random_uuid(), 6, 'EMPTY', 2, now(), now()),
  (gen_random_uuid(), 7, 'EMPTY', 8, now(), now()),
  (gen_random_uuid(), 8, 'EMPTY', 4, now(), now())
ON CONFLICT (table_number) DO NOTHING;

-- Menu categories (idempotent — only inserts if the name doesn't already exist)
INSERT INTO categories (id, name, image_url, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Sıcak İçecekler', null, 1, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Sıcak İçecekler');

INSERT INTO categories (id, name, image_url, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Soğuk İçecekler', null, 2, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Soğuk İçecekler');

INSERT INTO categories (id, name, image_url, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Tatlı', null, 3, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Tatlı');

INSERT INTO categories (id, name, image_url, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Ana Yemekler', null, 4, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Ana Yemekler');

INSERT INTO categories (id, name, image_url, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Burgerler', null, 5, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Burgerler');

-- ============================================================
-- Menu items — 5 per category (idempotent: skip if name exists)
-- ============================================================

-- Sıcak İçecekler (Hot Drinks)
INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Sıcak İçecekler' LIMIT 1),
       'Türk Kahvesi', 'Geleneksel yöntemle pişirilmiş köpüklü Türk kahvesi.', 4.50, null,
       'Türk kahvesi, su', null, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Türk Kahvesi');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Sıcak İçecekler' LIMIT 1),
       'Espresso', 'Yoğun ve aromatik tek shot espresso.', 3.50, null,
       'Espresso çekirdeği, su', null, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Espresso');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Sıcak İçecekler' LIMIT 1),
       'Cappuccino', 'Espresso üzerine buharla köpürtülmüş süt.', 5.50, null,
       'Espresso, süt, süt köpüğü', 'Süt', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Cappuccino');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Sıcak İçecekler' LIMIT 1),
       'Çay', 'Demlik çayı, yanında şeker ve limon ile.', 2.50, null,
       'Siyah çay, su', null, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Çay');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Sıcak İçecekler' LIMIT 1),
       'Sıcak Çikolata', 'Kremsi sıcak çikolata, marshmallow ile servis edilir.', 6.50, null,
       'Kakao, süt, şeker, marshmallow', 'Süt, Gluten', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Sıcak Çikolata');

-- Soğuk İçecekler (Cold Drinks)
INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Soğuk İçecekler' LIMIT 1),
       'Ice Latte', 'Soğuk süt üzerine çift shot espresso, buzlu servis.', 7.00, null,
       'Espresso, süt, buz', 'Süt', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Ice Latte');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Soğuk İçecekler' LIMIT 1),
       'Limonata', 'Taze sıkılmış limon suyu, nane ve buz ile.', 5.00, null,
       'Limon, şeker, su, nane, buz', null, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Limonata');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Soğuk İçecekler' LIMIT 1),
       'Portakal Suyu', 'Günlük taze sıkılmış portakal suyu.', 5.50, null,
       'Taze portakal', null, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Portakal Suyu');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Soğuk İçecekler' LIMIT 1),
       'Mango Smoothie', 'Taze mango, yoğurt ve bal ile hazırlanmış smoothie.', 8.50, null,
       'Mango, yoğurt, bal, buz', 'Süt', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Mango Smoothie');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Soğuk İçecekler' LIMIT 1),
       'Sparkling Water', 'Premium maden suyu, limon dilimiyle servis edilir.', 3.00, null,
       'Maden suyu, limon', null, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Sparkling Water');

-- Tatlı (Desserts)
INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Tatlı' LIMIT 1),
       'Cheesecake', 'Kremalı New York cheesecake, çilek sosu ile.', 12.00, null,
       'Krem peynir, kraker, şeker, yumurta, çilek', 'Süt, Yumurta, Gluten', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Cheesecake');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Tatlı' LIMIT 1),
       'Tiramisu', 'Klasik İtalyan tiramisusu, bitter çikolata tozu ile.', 13.00, null,
       'Mascarpone, espresso, bisküvi, yumurta, şeker', 'Süt, Yumurta, Gluten, Kafein', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Tiramisu');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Tatlı' LIMIT 1),
       'Baklava', 'Fıstıklı ev yapımı baklava, 4 dilim.', 10.00, null,
       'Yufka, fıstık, şeker, tereyağı', 'Gluten, Fıstık', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Baklava');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Tatlı' LIMIT 1),
       'Profiterol', 'Çikolata soslu krema dolu profiteroller.', 11.00, null,
       'Çoux hamuru, krema, çikolata sosu', 'Süt, Yumurta, Gluten', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Profiterol');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Tatlı' LIMIT 1),
       'Sütlaç', 'Fırında pişirilmiş geleneksel Türk sütlacı.', 8.50, null,
       'Süt, pirinç, şeker, vanilya', 'Süt', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Sütlaç');

-- Ana Yemekler (Main Dishes)
INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Ana Yemekler' LIMIT 1),
       'Izgara Somon', 'Limon tereyağı sosu ile servis edilen 200g ızgara somon.', 28.00, null,
       'Somon, limon, tereyağı, dereotu, sarımsak', 'Balık, Süt', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Izgara Somon');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Ana Yemekler' LIMIT 1),
       'Kuzu Pirzola', 'Fırında pişirilmiş 3 adet kuzu pirzola, mezgilli pilav ile.', 34.00, null,
       'Kuzu pirzola, pilav, baharatlar, zeytinyağı', null, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Kuzu Pirzola');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Ana Yemekler' LIMIT 1),
       'Tavuk Şiş', 'Marine edilmiş tavuk şiş, yanında pilav ve salata.', 22.00, null,
       'Tavuk göğsü, biber, domates, soğan, pilav', 'Gluten', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Tavuk Şiş');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Ana Yemekler' LIMIT 1),
       'Mantarlı Risotto', 'Kremsi porcini mantarlı risotto, parmesan ile.', 24.00, null,
       'Arborio pirinci, porcini mantarı, parmesan, beyaz şarap, tereyağı', 'Süt', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Mantarlı Risotto');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Ana Yemekler' LIMIT 1),
       'Karışık Izgara', 'Dana, tavuk ve kuzu şişten oluşan karışık ızgara tabağı.', 38.00, null,
       'Dana eti, tavuk, kuzu, biber, domates, pilav', null, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Karışık Izgara');

-- Burgerler (Burgers)
INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Burgerler' LIMIT 1),
       'Lumière Classic Burger', '200g dana köftesi, cheddar, karamelize soğan, özel sos.', 18.00, null,
       'Dana köfte, cheddar, soğan, domates, marul, sos, brioche ekmek', 'Gluten, Süt, Yumurta', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Lumière Classic Burger');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Burgerler' LIMIT 1),
       'Smoky BBQ Burger', 'Dana köfte, bacon, BBQ sos, kırmızı soğan halkası.', 21.00, null,
       'Dana köfte, bacon, BBQ sos, cheddar, soğan halkası, brioche ekmek', 'Gluten, Süt', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Smoky BBQ Burger');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Burgerler' LIMIT 1),
       'Crispy Chicken Burger', 'Çıtır tavuk fileto, coleslaw, jalapeño mayonez.', 17.00, null,
       'Tavuk fileto, coleslaw, jalapeño, mayonez, marul, brioche ekmek', 'Gluten, Yumurta', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Crispy Chicken Burger');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Burgerler' LIMIT 1),
       'Mushroom Swiss Burger', 'Dana köfte, sautéed mantar, İsviçre peyniri, trüf mayonez.', 22.00, null,
       'Dana köfte, mantar, İsviçre peyniri, trüf mayonez, brioche ekmek', 'Gluten, Süt, Yumurta', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Mushroom Swiss Burger');

INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
SELECT gen_random_uuid(), (SELECT id FROM categories WHERE name = 'Burgerler' LIMIT 1),
       'Veggie Burger', 'Nohut ve sebze köftesi, avokado, taze salsa.', 15.00, null,
       'Nohut, sebze, avokado, domates, marul, salsa, tam buğday ekmek', 'Gluten', true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Veggie Burger');

-- ============================================================
-- Product image URLs (Unsplash — runs idempotently on every startup)
-- ============================================================

-- Sıcak İçecekler
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1514432324607-3209d2be5d39?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Türk Kahvesi';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1521302080334-4bebac2763a6?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Espresso';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Cappuccino';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Çay';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1542990253-0d4e18c0f07a?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Sıcak Çikolata';

-- Soğuk İçecekler
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Ice Latte';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1621506289937-a8e234df4ef6?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Limonata';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Portakal Suyu';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1553361371-9b09b4b4c9e0?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Mango Smoothie';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1548839140-29a749e1cf4d?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Sparkling Water';

-- Tatlı
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Cheesecake';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Tiramisu';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1519676867240-d03d8f3f30b0?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Baklava';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Profiterol';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1553978461-46b8b12bb0d5?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Sütlaç';

-- Ana Yemekler
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1467003909585-2f8a72700288?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Izgara Somon';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1574484284002-952d92456975?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Kuzu Pirzola';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1603360946369-dc9bb6258143?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Tavuk Şiş';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1476124369491-e7dfd5d1fa0c?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Mantarlı Risotto';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1544025162-d76538e4e314?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Karışık Izgara';

-- Burgerler
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Lumière Classic Burger';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1553979459-d1ced8f4e94a?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Smoky BBQ Burger';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1561758033-d89a2eda5f5b?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Crispy Chicken Burger';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1586816001966-79b736ec8900?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Mushroom Swiss Burger';
UPDATE menu_items SET image_url = 'https://images.unsplash.com/photo-1520072959219-c782350cf6dd?w=400&h=400&fit=crop&q=80'
  WHERE name = 'Veggie Burger';
