-- ============================================================
-- Lumière Restaurant — Professional English Seed Data
-- ============================================================

-- Phase 1: Wipe old data (DISABLED to prevent data loss on restart)
-- DELETE FROM reviews;
-- DELETE FROM order_items; 
-- DELETE FROM orders;      
-- DELETE FROM qr_sessions;
-- DELETE FROM menu_item_extras;
-- DELETE FROM menu_items;
-- DELETE FROM categories;

-- Phase 2: Categories
INSERT INTO categories (id, name, image_url, display_order, is_active, created_at, updated_at)
VALUES
  ('c1111111-1111-1111-1111-111111111111', 'Hot Beverages',  'https://images.unsplash.com/photo-1544323246-07fcbe16d735?w=800&q=80', 1, true, now(), now()),
  ('c2222222-2222-2222-2222-222222222222', 'Cold Beverages', 'https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=800&q=80', 2, true, now(), now()),
  ('c3333333-3333-3333-3333-333333333333', 'Desserts',       'https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?w=800&q=80', 3, true, now(), now()),
  ('c4444444-4444-4444-4444-444444444444', 'Main Courses',   'https://images.unsplash.com/photo-1467003909585-2f8a72700288?w=800&q=80', 4, true, now(), now()),
  ('c5555555-5555-5555-5555-555555555555', 'Burgers',        'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800&q=80', 5, true, now(), now());

-- Phase 3: Menu Items (Using Valid UUIDs)
-- Hot Beverages
INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
VALUES
  ('a1111111-1111-1111-1111-111111111101', 'c1111111-1111-1111-1111-111111111111', 'Turkish Coffee', 'Traditional foamy Turkish coffee with rich aroma.', 4.50, 'https://images.unsplash.com/photo-1514432324607-3209d2be5d39?w=800&q=80', 'Coffee, Water', null, true, now(), now()),
  ('a1111111-1111-1111-1111-111111111102', 'c1111111-1111-1111-1111-111111111111', 'Espresso', 'Intense and aromatic single shot espresso.', 3.50, 'https://images.unsplash.com/photo-1521302080334-4bebac2763a6?w=800&q=80', 'Espresso beans', null, true, now(), now()),
  ('a1111111-1111-1111-1111-111111111103', 'c1111111-1111-1111-1111-111111111111', 'Cappuccino', 'Espresso topped with steamed milk and creamy foam.', 5.50, 'https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=800&q=80', 'Espresso, Milk', 'Milk', true, now(), now());

-- Cold Beverages
INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
VALUES
  ('a2222222-2222-2222-2222-222222222201', 'c2222222-2222-2222-2222-222222222222', 'Iced Latte', 'Chilled espresso balanced with smooth milk over ice.', 7.00, 'https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=800&q=80', 'Espresso, Milk, Ice', 'Milk', true, now(), now()),
  ('a2222222-2222-2222-2222-222222222202', 'c2222222-2222-2222-2222-222222222222', 'Fresh Lemonade', 'Zesty lemons crushed with mint leaves and ice.', 5.50, 'https://images.unsplash.com/photo-1621506289937-a8e234df4ef6?w=800&q=80', 'Lemon, Sugar, Mint', null, true, now(), now()),
  ('a2222222-2222-2222-2222-222222222203', 'c2222222-2222-2222-2222-222222222222', 'Classic Mojito', 'Fresh mint, lime, sugar, and sparkling water.', 9.50, 'https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=800&q=80', 'Mint, Lime, Sugar, Soda', null, true, now(), now());

-- Desserts
INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
VALUES
  ('a3333333-3333-3333-3333-333333333301', 'c3333333-3333-3333-3333-333333333333', 'Classic Cheesecake', 'Creamy NY style cheesecake with strawberry sauce.', 12.00, 'https://images.unsplash.com/photo-1533134242443-d4fd215305ad?w=800&q=80', 'Cream cheese, Strawberries', 'Milk, Gluten, Egg', true, now(), now()),
  ('a3333333-3333-3333-3333-333333333302', 'c3333333-3333-3333-3333-333333333333', 'Fine Tiramisu', 'Authentic Italian tiramisu with bitter cocoa.', 13.00, 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=800&q=80', 'Mascarpone, Espresso', 'Milk, Egg, Caffeine', true, now(), now()),
  ('a3333333-3333-3333-3333-333333333303', 'c3333333-3333-3333-3333-333333333333', 'Blueberry Muffin', 'Soft, fluffy muffin packed with fresh blueberries.', 6.50, 'https://images.unsplash.com/photo-1550617931-e17a7b70dce2?w=800&q=80', 'Blueberries, Flour, Milk', 'Gluten, Milk, Egg', true, now(), now());

-- Main Courses
INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
VALUES
  ('a4444444-4444-4444-4444-444444444401', 'c4444444-4444-4444-4444-444444444444', 'Grilled Salmon', 'Premium Atlantic salmon with asparagus and lemon butter.', 28.00, 'https://images.unsplash.com/photo-1467003909585-2f8a72700288?w=800&q=80', 'Salmon, Asparagus', 'Fish', true, now(), now()),
  ('a4444444-4444-4444-4444-444444444402', 'c4444444-4444-4444-4444-444444444444', 'Pizza Margherita', 'San Marzano tomatoes, buffalo mozzarella, fresh basil.', 16.00, 'https://images.unsplash.com/photo-1513104890138-7c749659a591?w=800&q=80', 'Tomato, Mozzarella, Basil', 'Gluten, Milk', true, now(), now()),
  ('a4444444-4444-4444-4444-444444444403', 'c4444444-4444-4444-4444-444444444444', 'Ribeye Steak', '400g grass-fed ribeye, roasted garlic, rosemary.', 42.00, 'https://images.unsplash.com/photo-1600891964599-f61ba0e24092?w=800&q=80', 'Beef, Garlic, Rosemary', null, true, now(), now()),
  ('a4444444-4444-4444-4444-444444444404', 'c4444444-4444-4444-4444-444444444444', 'Pasta Carbonara', 'Creamy sauce with guanciale, pecorino, and black pepper.', 22.00, 'https://images.unsplash.com/photo-1546548970-71785318a17b?w=800&q=80', 'Spaghetti, Guanciale, Egg', 'Gluten, Egg, Milk', true, now(), now());

-- Burgers
INSERT INTO menu_items (id, category_id, name, description, price, image_url, ingredients, allergens, is_available, created_at, updated_at)
VALUES
  ('a5555555-5555-5555-5555-555555555501', 'c5555555-5555-5555-5555-555555555555', 'Lumière Classic', '200g beef, aged cheddar, caramelized onions.', 18.00, 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800&q=80', 'Beef, Cheddar, Brioche', 'Milk, Gluten, Egg', true, now(), now()),
  ('a5555555-5555-5555-5555-555555555502', 'c5555555-5555-5555-5555-555555555555', 'Smoky BBQ', 'Beef patty, double bacon, house BBQ sauce.', 21.00, 'https://images.unsplash.com/photo-1553979459-d1ced8f4e94a?w=800&q=80', 'Beef, Bacon, BBQ Sauce', 'Gluten, Milk', true, now(), now());

-- Phase 4: MenuItem Extras (Using gen_random_uuid() or fixed)
INSERT INTO menu_item_extras (id, menu_item_id, name, description, price_surcharge, created_at, updated_at)
VALUES
  (gen_random_uuid(), 'a1111111-1111-1111-1111-111111111102', 'Double shot', 'Add another espresso shot', 2.00, now(), now()),
  (gen_random_uuid(), 'a1111111-1111-1111-1111-111111111103', 'Oat Milk', 'Plant-based milk alternative', 1.50, now(), now()),
  (gen_random_uuid(), 'a1111111-1111-1111-1111-111111111103', 'Caramel Syrup', 'Sweet richness', 1.00, now(), now()),
  (gen_random_uuid(), 'a5555555-5555-5555-5555-555555555501', 'Extra Cheddar', 'More cheese please!', 2.50, now(), now()),
  (gen_random_uuid(), 'a5555555-5555-5555-5555-555555555501', 'Double Beef', 'Hungry? Make it double', 10.00, now(), now()),
  (gen_random_uuid(), 'a3333333-3333-3333-3333-333333333301', 'Vanilla Ice Cream', 'A cold scoop on the side', 4.00, now(), now()),
  (gen_random_uuid(), 'a4444444-4444-4444-4444-444444444403', 'Truffle Butter', 'Luxury topping', 5.00, now(), now()),
  (gen_random_uuid(), 'a4444444-4444-4444-4444-444444444402', 'Extra Buffalo Mozzarella', 'Even more creaminess', 4.50, now(), now());

-- Phase 5: Update Tables to English Name
UPDATE restaurant_tables SET name = 'Table ' || table_number WHERE name LIKE 'Masa%';
