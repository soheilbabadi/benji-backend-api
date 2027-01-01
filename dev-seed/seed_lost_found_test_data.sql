-- Dev/test seed: 15 test pets + 15 LOST ads + 15 FOUND ads.
-- Idempotent: deterministic UUIDv5 ids + ON CONFLICT DO NOTHING.
-- Test-data marker: every generated row has user_id/owner_id of the
-- dedicated dev user and descriptions contain the [تست] marker.
BEGIN;

-- 15 test pets, each owned by the existing dev user.
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('bc805999-fde2-52d0-9bbe-210eead77100', 'c9053a9b-6734-4374-97dd-860fff091746', 'برفی', 'CAT', 'FEMALE', 'LOST',
       'سفید', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', 'تهران', NULL,
       '[تست] گربه ماده سفید با چشم‌های سبز که دو روز پیش از خانه در سعادت‌آباد گم شد. گردن‌بند آبی با برچسب دارد و بسیار مهربان اما کمی ترسو است.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 1 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('31eee152-7a1a-56b7-af4e-c725a2f09f35', 'c9053a9b-6734-4374-97dd-860fff091746', 'پشمک', 'CAT', 'MALE', 'LOST',
       'خاکستری راه‌راه', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', 'کرج', NULL,
       '[تست] گربه خاکستری راه‌راه سه ساله که دیروز هنگام باز بودن پنجره آشپزخانه بیرون رفت. کمی چاق و آرام است و روی گوش چپش یک بریدگی قدیمی دیده می‌شود.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 2 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('e70cebd3-0163-5692-b402-cd5cc55d41e8', 'c9053a9b-6734-4374-97dd-860fff091746', 'لئو', 'DOG', 'MALE', 'LOST',
       'قهوه‌ای', 'f9a79955-8e62-5eac-aa2b-7727ba9ac49b', 'مشهد', 'IR8812345001',
       '[تست] سگ نر گلدن رتریور یک‌ساله که دیروز هنگام پیاده‌روی از بند گسسته و فرار کرد. بسیار اجتماعی است و نامش را می‌شناسد. گردن‌بند قرمز با پلاک تماس به گردن دارد.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 3 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('9a0396e1-6ae3-59ac-a696-ed9c629ba543', 'c9053a9b-6734-4374-97dd-860fff091746', 'میلو', 'DOG', 'MALE', 'LOST',
       'طلایی', '116e3282-340f-5005-8d12-652c24277c13', 'اصفهان', NULL,
       '[تست] توله لابرادور طلایی شش‌ماهه که سه روز پیش از خانه در نزدیک میدان نقش جهان گم شد. واکسین‌های کامل را نزده و بسیار بازیگوش است و از صدای سگ‌های بزرگ می‌ترسد.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 4 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('5c3c7dd7-2dd7-5076-99f9-d489f2ea4266', 'c9053a9b-6734-4374-97dd-860fff091746', 'بل', 'DOG', 'MALE', 'LOST',
       'مشکی و قهوه‌ای', 'bab340eb-391c-5e18-8e03-e47019fde0c8', 'شیراز', 'IR8812345002',
       '[تست] داوبرمن نر دو ساله که پنج روز پیش در خیابان حافظ گم شد. گوش‌هایش برش نخورده و موهای کوتاه دارد. بسیار وفادار است و با غریبه‌ها محتاط رفتار می‌کند.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 5 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('c4cf97cb-a553-5bab-aaf4-da7268f36320', 'c9053a9b-6734-4374-97dd-860fff091746', 'راکی', 'DOG', 'MALE', 'LOST',
       'قهوه‌ای روشن', '1c9d7727-d606-506c-bcb6-48e2f7c398ad', 'تبریز', NULL,
       '[تست] بیگل قهوه‌ای روشن چهار ساله که شش روز پیش هنگام ماهیگیری از صاحبش دور شد. گوش‌های آویزان و دم کوتاه دارد و به سوت صاحبش جواب می‌دهد.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 6 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('7ce7b60a-e3ce-565e-9dc8-f17997cc5fce', 'c9053a9b-6734-4374-97dd-860fff091746', 'پیشی', 'CAT', 'FEMALE', 'LOST',
       'سفید و نارنجی', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', 'رشت', NULL,
       '[تست] گربه سفید و نارنجی ماده که دو روز پیش از حیاط خانه در رشت گم شد. کمی چاق است و وقتی گرسنه است صدای بلندی دارد. بسیار اجتماعی است.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 7 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('dbf630b7-0127-5e51-9a44-923ce411fdc4', 'c9053a9b-6734-4374-97dd-860fff091746', 'موکا', 'CAT', 'FEMALE', 'LOST',
       'قهوه‌ای تیره', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', 'قزوین', NULL,
       '[تست] گربه قهوه‌ای تیره ماده که هفت روز پیش از پنجره طبقه سوم بیرون رفت. فقط غذای مرغانه می‌خورد و به صدای غذا خوردن توجه می‌کند. بسیار آرام است.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 8 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('6e57e819-072f-5838-91db-6e68c036f993', 'c9053a9b-6734-4374-97dd-860fff091746', 'کیتی', 'CAT', 'FEMALE', 'LOST',
       'نقره‌ای', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', 'تهران', NULL,
       '[تست] گربه نقره‌ای کوتاه‌مو یک‌ساله که دیروز روی بالکن خانه پرید و گم شد. چشم‌هایش عسلی است و به صدای باز کردن کنسرو توجه می‌کند.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 9 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('01b88b06-7968-5a8e-b23c-a378480cc79b', 'c9053a9b-6734-4374-97dd-860fff091746', 'تامی', 'DOG', 'MALE', 'LOST',
       'کرم', '6a237322-898d-5160-8390-6f26deb161ed', 'کرج', NULL,
       '[تست] شیه‌تزو کرم رنگ سه ساله که سه روز پیش از پارک بیرون دوید و گم شد. موهای بلندش گره خورده و به قلاده زنگ‌دار نیاز دارد. بسیار بازیگوش است.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 10 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('7b4a7f74-703f-59e9-82d5-5579421ae8e1', 'c9053a9b-6734-4374-97dd-860fff091746', 'مکس', 'DOG', 'MALE', 'LOST',
       'سفید و قهوه‌ای', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', 'مشهد', NULL,
       '[تست] سگ مخلوط سفید و قهوه‌ای چهار ساله که چهار روز پیش هنگام سفر خانوادگی از مهمان‌پذیر فرار کرد. کمی لاغر است و راه رفتنش لنگش دارد.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 11 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('5aa7dba6-7b16-5a27-a30a-18dfff5762c9', 'c9053a9b-6734-4374-97dd-860fff091746', 'سیگما', 'DOG', 'FEMALE', 'LOST',
       'طلایی', 'f9a79955-8e62-5eac-aa2b-7727ba9ac49b', 'اصفهان', 'IR8812345003',
       '[تست] گلدن رتریور ماده طلایی که دو روز پیش از باشگاه ورزشی گم شد. بسیار فعال است و روزی دو ساعت پیاده‌روی نیاز دارد. قلاده مشکی با پلاک نقره‌ای به گردن دارد.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 12 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('d658315c-eccd-545d-8d73-a45442466e66', 'c9053a9b-6734-4374-97dd-860fff091746', 'دودی', 'CAT', 'MALE', 'LOST',
       'خاکستری', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', 'شیراز', NULL,
       '[تست] گربه خاکستری ماده که پنج روز پیش از کتابفروشی حافظ گم شد. گوش‌هایش رو به عقب است و وقتی می‌ترسد خودش را جمع می‌کند. بسیار مهربان است.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 13 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('b00ffa24-cbea-5b58-a217-aa07152a4f62', 'c9053a9b-6734-4374-97dd-860fff091746', 'نوا', 'DOG', 'FEMALE', 'LOST',
       'مشکی', 'bab340eb-391c-5e18-8e03-e47019fde0c8', 'تبریز', 'IR8812345004',
       '[تست] داوبرمن ماده مشکی که دیروز شب هنگام طوفان از حیاط گم شد. بسیار آموزش‌دیده است و فرمان‌ها را می‌فهمد. از صدای رعد و برق می‌ترسد.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 14 * interval '1 day')
ON CONFLICT (id) DO NOTHING;
INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('4af784ed-375d-5ec8-bd2d-c741b36fb983', 'c9053a9b-6734-4374-97dd-860fff091746', 'بادوم', 'CAT', 'MALE', 'LOST',
       'نقره‌ای دودی', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', 'رشت', NULL,
       '[تست] گربه نقره‌ای دودی که شش روز پیش از انبار خانه بیرون رفت. بسیار ساکت است و وقتی گرسنه است صدای بلندی دارد. چشم‌هایش سبز روشن است.', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z'::timestamptz - 15 * interval '1 day')
ON CONFLICT (id) DO NOTHING;

-- 15 LOST advertisements: published test records (dev seeding, no payments).
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('00b9a829-a3b1-5fe0-af0e-d0c952d4af68', '30cccefb-3d7d-5346-9bdb-2017ec6bbabb', 'c9053a9b-6734-4374-97dd-860fff091746', 'bc805999-fde2-52d0-9bbe-210eead77100',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'CAT', 'FEMALE', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', '[تست] برفی', 'سفید',
       NULL,
       '[تست] گربه ماده سفید با چشم‌های سبز که دو روز پیش از خانه در سعادت‌آباد گم شد. گردن‌بند آبی با برچسب دارد و بسیار مهربان اما کمی ترسو است.',
       '2027-01-01T09:00:00Z'::timestamptz - 1 * interval '1 day',
       'Iran', 'تهران', 'سعادت‌آباد', 35.758, 51.41,
       'NEIGHBORHOOD', 'PHONE', '+989121000000', 500000,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('26dfed58-ebaf-5908-8ee8-bc98b9bcb069', '15db5ec7-2834-5e34-ab2d-fd1fd2f76083', 'c9053a9b-6734-4374-97dd-860fff091746', '31eee152-7a1a-56b7-af4e-c725a2f09f35',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'CAT', 'MALE', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', '[تست] پشمک', 'خاکستری راه‌راه',
       NULL,
       '[تست] گربه خاکستری راه‌راه سه ساله که دیروز هنگام باز بودن پنجره آشپزخانه بیرون رفت. کمی چاق و آرام است و روی گوش چپش یک بریدگی قدیمی دیده می‌شود.',
       '2027-01-01T09:00:00Z'::timestamptz - 2 * interval '1 day',
       'Iran', 'کرج', 'میدان شهید بهشتی', 35.837, 50.994,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('bb65e0f9-73d2-5d8e-a721-3ec7b6e898d4', 'c87742f6-bd9c-5fa4-8292-8bdac31f60ed', 'c9053a9b-6734-4374-97dd-860fff091746', 'e70cebd3-0163-5692-b402-cd5cc55d41e8',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'DOG', 'MALE', 'f9a79955-8e62-5eac-aa2b-7727ba9ac49b', '[تست] لئو', 'قهوه‌ای',
       NULL,
       '[تست] سگ نر گلدن رتریور یک‌ساله که دیروز هنگام پیاده‌روی از بند گسسته و فرار کرد. بسیار اجتماعی است و نامش را می‌شناسد. گردن‌بند قرمز با پلاک تماس به گردن دارد.',
       '2027-01-01T09:00:00Z'::timestamptz - 3 * interval '1 day',
       'Iran', 'مشهد', 'بلوار وکیل‌آباد', 36.3, 59.6,
       'NEIGHBORHOOD', 'PHONE', '+989121000002', NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('4cc82eea-7690-5277-86f5-d64ef653d8a3', 'f0cd92a4-4ae9-5762-9867-109a37453f40', 'c9053a9b-6734-4374-97dd-860fff091746', '9a0396e1-6ae3-59ac-a696-ed9c629ba543',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'DOG', 'MALE', '116e3282-340f-5005-8d12-652c24277c13', '[تست] میلو', 'طلایی',
       NULL,
       '[تست] توله لابرادور طلایی شش‌ماهه که سه روز پیش از خانه در نزدیک میدان نقش جهان گم شد. واکسین‌های کامل را نزده و بسیار بازیگوش است و از صدای سگ‌های بزرگ می‌ترسد.',
       '2027-01-01T09:00:00Z'::timestamptz - 4 * interval '1 day',
       'Iran', 'اصفهان', 'میدان نقش جهان', 32.657, 51.678,
       'NEIGHBORHOOD', 'IN_APP', NULL, 2000000,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('224ba41c-c34c-553c-8a62-3a50616503ef', 'f20518fb-c3a0-5486-9655-58c62d441484', 'c9053a9b-6734-4374-97dd-860fff091746', '5c3c7dd7-2dd7-5076-99f9-d489f2ea4266',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'DOG', 'MALE', 'bab340eb-391c-5e18-8e03-e47019fde0c8', '[تست] بل', 'مشکی و قهوه‌ای',
       NULL,
       '[تست] داوبرمن نر دو ساله که پنج روز پیش در خیابان حافظ گم شد. گوش‌هایش برش نخورده و موهای کوتاه دارد. بسیار وفادار است و با غریبه‌ها محتاط رفتار می‌کند.',
       '2027-01-01T09:00:00Z'::timestamptz - 5 * interval '1 day',
       'Iran', 'شیراز', 'خیابان حافظ', 29.59, 52.58,
       'NEIGHBORHOOD', 'PHONE', '+989121000004', NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('bea9401e-6ca8-58d4-b53f-fbc5c848de04', 'da63f734-1bd2-57b9-983a-2877aba34701', 'c9053a9b-6734-4374-97dd-860fff091746', 'c4cf97cb-a553-5bab-aaf4-da7268f36320',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'DOG', 'MALE', '1c9d7727-d606-506c-bcb6-48e2f7c398ad', '[تست] راکی', 'قهوه‌ای روشن',
       NULL,
       '[تست] بیگل قهوه‌ای روشن چهار ساله که شش روز پیش هنگام ماهیگیری از صاحبش دور شد. گوش‌های آویزان و دم کوتاه دارد و به سوت صاحبش جواب می‌دهد.',
       '2027-01-01T09:00:00Z'::timestamptz - 6 * interval '1 day',
       'Iran', 'تبریز', 'خیابان ولیعصر', 38.08, 46.29,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('393b017e-5377-5053-a6a6-0317f58092c6', '89507434-732b-50d4-af7b-f20581cf9ad2', 'c9053a9b-6734-4374-97dd-860fff091746', '7ce7b60a-e3ce-565e-9dc8-f17997cc5fce',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'CAT', 'FEMALE', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', '[تست] پیشی', 'سفید و نارنجی',
       NULL,
       '[تست] گربه سفید و نارنجی ماده که دو روز پیش از حیاط خانه در رشت گم شد. کمی چاق است و وقتی گرسنه است صدای بلندی دارد. بسیار اجتماعی است.',
       '2027-01-01T09:00:00Z'::timestamptz - 7 * interval '1 day',
       'Iran', 'رشت', 'خیابان گیلان', 37.28, 49.58,
       'NEIGHBORHOOD', 'PHONE', '+989121000006', 3500000,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('6b70847f-f60b-5089-95c5-c36af3540740', 'dc65cb47-a31e-5b97-b552-72e5d1f53b28', 'c9053a9b-6734-4374-97dd-860fff091746', 'dbf630b7-0127-5e51-9a44-923ce411fdc4',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'CAT', 'FEMALE', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', '[تست] موکا', 'قهوه‌ای تیره',
       NULL,
       '[تست] گربه قهوه‌ای تیره ماده که هفت روز پیش از پنجره طبقه سوم بیرون رفت. فقط غذای مرغانه می‌خورد و به صدای غذا خوردن توجه می‌کند. بسیار آرام است.',
       '2027-01-01T09:00:00Z'::timestamptz - 8 * interval '1 day',
       'Iran', 'قزوین', 'میدان ملت', 36.27, 50.0,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('4b8d6f1a-0c68-57d1-a554-be91e451fac5', '278f5974-947d-559e-88e3-4e538d05f81a', 'c9053a9b-6734-4374-97dd-860fff091746', '6e57e819-072f-5838-91db-6e68c036f993',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'CAT', 'FEMALE', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', '[تست] کیتی', 'نقره‌ای',
       NULL,
       '[تست] گربه نقره‌ای کوتاه‌مو یک‌ساله که دیروز روی بالکن خانه پرید و گم شد. چشم‌هایش عسلی است و به صدای باز کردن کنسرو توجه می‌کند.',
       '2027-01-01T09:00:00Z'::timestamptz - 9 * interval '1 day',
       'Iran', 'تهران', 'بلوار سعادت‌آباد', 35.76, 51.42,
       'NEIGHBORHOOD', 'PHONE', '+989121000008', NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('59d11f0d-9d5a-56fe-a74b-e4d642b21273', 'a2f72881-9f88-5539-8745-5f2de64c07f0', 'c9053a9b-6734-4374-97dd-860fff091746', '01b88b06-7968-5a8e-b23c-a378480cc79b',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'DOG', 'MALE', '6a237322-898d-5160-8390-6f26deb161ed', '[تست] تامی', 'کرم',
       NULL,
       '[تست] شیه‌تزو کرم رنگ سه ساله که سه روز پیش از پارک بیرون دوید و گم شد. موهای بلندش گره خورده و به قلاده زنگ‌دار نیاز دارد. بسیار بازیگوش است.',
       '2027-01-01T09:00:00Z'::timestamptz - 10 * interval '1 day',
       'Iran', 'کرج', 'میدان آزادی', 35.84, 51.0,
       'NEIGHBORHOOD', 'IN_APP', NULL, 5000000,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('1c8d7a66-fe37-5ebd-bc31-68f7d32daaac', '7c3563da-b124-5da7-9830-de73fba9d7ba', 'c9053a9b-6734-4374-97dd-860fff091746', '7b4a7f74-703f-59e9-82d5-5579421ae8e1',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'DOG', 'MALE', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', '[تست] مکس', 'سفید و قهوه‌ای',
       NULL,
       '[تست] سگ مخلوط سفید و قهوه‌ای چهار ساله که چهار روز پیش هنگام سفر خانوادگی از مهمان‌پذیر فرار کرد. کمی لاغر است و راه رفتنش لنگش دارد.',
       '2027-01-01T09:00:00Z'::timestamptz - 11 * interval '1 day',
       'Iran', 'مشهد', 'هدهای حقانی', 36.31, 59.56,
       'NEIGHBORHOOD', 'PHONE', '+989121000010', NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('18a3c6d1-0df6-5319-b768-6693faa22a26', '18949670-5628-50b4-bb06-0d1c5cedd1b0', 'c9053a9b-6734-4374-97dd-860fff091746', '5aa7dba6-7b16-5a27-a30a-18dfff5762c9',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'DOG', 'FEMALE', 'f9a79955-8e62-5eac-aa2b-7727ba9ac49b', '[تست] سیگما', 'طلایی',
       NULL,
       '[تست] گلدن رتریور ماده طلایی که دو روز پیش از باشگاه ورزشی گم شد. بسیار فعال است و روزی دو ساعت پیاده‌روی نیاز دارد. قلاده مشکی با پلاک نقره‌ای به گردن دارد.',
       '2027-01-01T09:00:00Z'::timestamptz - 12 * interval '1 day',
       'Iran', 'اصفهان', 'چراغ‌آباد', 32.66, 51.69,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('75eac50b-864e-5524-9201-77523269830b', '91f520a1-6d0e-5d58-b89b-d7623dfdb66a', 'c9053a9b-6734-4374-97dd-860fff091746', 'd658315c-eccd-545d-8d73-a45442466e66',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'CAT', 'MALE', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', '[تست] دودی', 'خاکستری',
       NULL,
       '[تست] گربه خاکستری ماده که پنج روز پیش از کتابفروشی حافظ گم شد. گوش‌هایش رو به عقب است و وقتی می‌ترسد خودش را جمع می‌کند. بسیار مهربان است.',
       '2027-01-01T09:00:00Z'::timestamptz - 13 * interval '1 day',
       'Iran', 'شیراز', 'خیابان حافظ', 29.6, 52.54,
       'NEIGHBORHOOD', 'PHONE', '+989121000012', 6500000,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('dd08ed73-ee93-50ef-8efc-066f04603cc8', '38c6bdc6-4262-5d30-8a61-1213d9d69c9d', 'c9053a9b-6734-4374-97dd-860fff091746', 'b00ffa24-cbea-5b58-a217-aa07152a4f62',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'DOG', 'FEMALE', 'bab340eb-391c-5e18-8e03-e47019fde0c8', '[تست] نوا', 'مشکی',
       NULL,
       '[تست] داوبرمن ماده مشکی که دیروز شب هنگام طوفان از حیاط گم شد. بسیار آموزش‌دیده است و فرمان‌ها را می‌فهمد. از صدای رعد و برق می‌ترسد.',
       '2027-01-01T09:00:00Z'::timestamptz - 14 * interval '1 day',
       'Iran', 'تبریز', 'خیابان ساعی', 38.07, 46.3,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('6cce0629-8244-5170-b9fc-12de930beae0', 'c27ba804-7c9a-5423-a08d-00d17502e3e1', 'c9053a9b-6734-4374-97dd-860fff091746', '4af784ed-375d-5ec8-bd2d-c741b36fb983',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       'CAT', 'MALE', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', '[تست] بادوم', 'نقره‌ای دودی',
       NULL,
       '[تست] گربه نقره‌ای دودی که شش روز پیش از انبار خانه بیرون رفت. بسیار ساکت است و وقتی گرسنه است صدای بلندی دارد. چشم‌هایش سبز روشن است.',
       '2027-01-01T09:00:00Z'::timestamptz - 15 * interval '1 day',
       'Iran', 'رشت', 'خیابان شهید', 37.29, 49.6,
       'NEIGHBORHOOD', 'PHONE', '+989121000014', NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;

-- 15 FOUND advertisements: published test records (dev seeding, no payments).
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('7e0e0d81-fff9-515c-9cc7-ea172dab0498', 'fcd0e5dc-4f1f-52d1-92e5-65f4dd01001e', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'CAT', 'UNKNOWN', '2fac3d4e-5a61-7b82-93a4-b5c6d7e8f90a', 'ناشناس', 'سفید',
       NULL,
       '[تست] گربه سفید کوتاه‌مو را صبح امروز نزدیک پارک لاله یافتیم. سالم و تمیز است و گردن‌بند قرمز کوچکی به گردن دارد اما برچسبی روی آن نیست. بسیار مهربان است و غذا می‌خورد.',
       '2027-01-01T09:00:00Z'::timestamptz - 1 * interval '1 day',
       'Iran', 'تهران', 'پارک لاله', 35.77, 51.43,
       'NEIGHBORHOOD', 'PHONE', '+989132000000', 300000,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('2479219e-3f58-5f4a-81ba-df8dd5448061', '0e1ac685-b0f8-5b8a-a161-fde815682708', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'DOG', 'MALE', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', 'ناشناس', 'قهوه‌ای',
       NULL,
       '[تست] سگ مخلوط قهوه‌ای را دیروز شب کنار خیابان چیتگر دیدیم. لاغر است و یک لکه سفید روی سینه دارد. وقتی صدای غذا می‌آید توجه می‌کند.',
       '2027-01-01T09:00:00Z'::timestamptz - 2 * interval '1 day',
       'Iran', 'کرج', 'پارک چیتگر', 35.85, 51.05,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('2ad9b310-21d1-548a-b53e-6fc1d55190d1', '1e4d247c-0020-5d18-b4d1-68b8b9afb654', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'CAT', 'FEMALE', '2fac3d4e-5a61-7b82-93a4-b5c6d7e8f90a', 'ناشناس', 'نقره‌ای',
       NULL,
       '[تست] گربه نقره‌ای ماده را امروز صبح روی سقف پارکینگ یافتیم. چشم‌هایش آبی است و گوش چپش بریدگی دارد. بسیار آرام است و از دست انسان نمی‌ترسد.',
       '2027-01-01T09:00:00Z'::timestamptz - 3 * interval '1 day',
       'Iran', 'مشهد', 'هدهای حقانی', 36.32, 59.57,
       'NEIGHBORHOOD', 'PHONE', '+989132000002', NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('0ea8286d-14dc-5e2b-9973-252725061740', '997c2ba3-6b1a-5b23-9043-7e8e8bec5c70', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'DOG', 'FEMALE', 'f9a79955-8e62-5eac-aa2b-7727ba9ac49b', 'ناشناس', 'طلایی',
       NULL,
       '[تست] گلدن رتریور طلایی را نزدیک چراغ‌آباد امروز یافتیم. بسیار اجتماعی است و قلاده چرمی قهوه‌ای بدون پلاک به گردن دارد. تمیز و مرتب است.',
       '2027-01-01T09:00:00Z'::timestamptz - 4 * interval '1 day',
       'Iran', 'اصفهان', 'چراغ‌آباد', 32.67, 51.7,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('fcf0852f-2f0a-52d6-a581-8b4c724fa495', '50ba39b3-8e09-5803-91b9-d1906b93d54b', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'CAT', 'MALE', '2fac3d4e-5a61-7b82-93a4-b5c6d7e8f90a', 'ناشناس', 'خاکستری راه‌راه',
       NULL,
       '[تست] گربه خاکستری راه‌راه را دیروز نزدیک دانشکده یافتیم. کمی ترسو است اما غذا می‌خورد. روی یک انگشت جلیش پابند کوچک وجود دارد.',
       '2027-01-01T09:00:00Z'::timestamptz - 5 * interval '1 day',
       'Iran', 'شیراز', 'خیابان حافظ', 29.61, 52.55,
       'NEIGHBORHOOD', 'PHONE', '+989132000004', 1500000,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('c0022e53-6b12-5c6d-8bae-1729d4e8b390', 'f3c58ee0-affc-5e60-a4f4-6e9af49b6d1f', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'DOG', 'MALE', 'bab340eb-391c-5e18-8e03-e47019fde0c8', 'ناشناس', 'مشکی',
       NULL,
       '[تست] داوبرمن مشکی را امروز نزدیک خیابان ولیعصر یافتیم. بسیار آموزش‌دیده به نظر می‌رسد و وقتی صدا می‌کنید می‌آید. گردن‌بند ضخیم مشکی دارد.',
       '2027-01-01T09:00:00Z'::timestamptz - 6 * interval '1 day',
       'Iran', 'تبریز', 'خیابان ولیعصر', 38.09, 46.31,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('5c31bb02-c6cc-5f69-8f14-99a5046f027a', '43b3b63e-da88-5813-82b9-67f9f2d4aa2a', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'CAT', 'UNKNOWN', '2fac3d4e-5a61-7b82-93a4-b5c6d7e8f90a', 'ناشناس', 'سفید و نارنجی',
       NULL,
       '[تست] گربه سفید و نارنجی را دیروز نزدیک بازار رشت یافتیم. بسیار اجتماعی است و با آدم‌ها راحت است. چشم‌هایش سبز است.',
       '2027-01-01T09:00:00Z'::timestamptz - 7 * interval '1 day',
       'Iran', 'رشت', 'خیابان گیلان‌شهر', 37.3, 49.61,
       'NEIGHBORHOOD', 'PHONE', '+989132000006', NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('43a5342f-9893-5334-9a3c-34615963e45b', 'd48389f4-6e5f-5b20-9a13-d9b6deb5fb2b', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'DOG', 'FEMALE', '6a237322-898d-5160-8390-6f26deb161ed', 'ناشناس', 'کرم',
       NULL,
       '[تست] شیه‌تزو کرم را نزدیک میدان ملت یافتیم. موهایش نیاز به هرس دارد و وقتی غذا می‌خورد بسیار فعال است. پلاک روی قلاده ندارد.',
       '2027-01-01T09:00:00Z'::timestamptz - 8 * interval '1 day',
       'Iran', 'قزوین', 'میدان ملت', 36.28, 50.01,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('3f17f13c-2600-58a1-8f85-023f33c580b1', '811bf816-4710-5557-b99c-9526f053bac4', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'CAT', 'FEMALE', '2fac3d4e-5a61-7b82-93a4-b5c6d7e8f90a', 'ناشناس', 'قهوه‌ای تیره',
       NULL,
       '[تست] گربه قهوه‌ای تیره را نزدیک سعادت‌آباد یافتیم. بسیار خجالتی است و وقتی نزدیک می‌شود فرار می‌کند اما غذا می‌خورد.',
       '2027-01-01T09:00:00Z'::timestamptz - 9 * interval '1 day',
       'Iran', 'تهران', 'سعادت‌آباد', 35.78, 51.44,
       'NEIGHBORHOOD', 'PHONE', '+989132000008', 2700000,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('175f2c89-72c6-51eb-a4b4-c7c9ee4624dc', '4df33256-b04a-5e50-bfaf-40b6507b56ab', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'DOG', 'MALE', '0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8', 'ناشناس', 'سفید و قهوه‌ای',
       NULL,
       '[تست] سگ مخلوط سفید و قهوه‌ای را نزدیک میدان آزادی یافتیم. کمی لنگ می‌زند و وقتی صدا می‌کنید توجه می‌کند. قلاده یدک دارد.',
       '2027-01-01T09:00:00Z'::timestamptz - 10 * interval '1 day',
       'Iran', 'کرج', 'میدان آزادی', 35.86, 51.01,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('741204e5-fffc-5b01-8508-d57b527a27d0', '4f65c74c-f99a-50a1-a574-bc4195ca4fb4', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'CAT', 'MALE', '2fac3d4e-5a61-7b82-93a4-b5c6d7e8f90a', 'ناشناس', 'نقره‌ای دودی',
       NULL,
       '[تست] گربه نقره‌ای دودی را نزدیک وکیل‌آباد یافتیم. بسیار تمیز است و چشم‌هایش عسلی است. وقتی گرسنه است صدای میو می‌کند.',
       '2027-01-01T09:00:00Z'::timestamptz - 11 * interval '1 day',
       'Iran', 'مشهد', 'وکیل‌آباد', 36.33, 59.58,
       'NEIGHBORHOOD', 'PHONE', '+989132000010', NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('5b74da9a-4acf-5724-aa45-39686d8f0da2', '3a070326-d647-5baf-b32b-3edea202a9ad', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'DOG', 'UNKNOWN', '1c9d7727-d606-506c-bcb6-48e2f7c398ad', 'ناشناس', 'قهوه‌ای روشن',
       NULL,
       '[تست] بیگل قهوه‌ای روشن را نزدیک نقش جهان یافتیم. بسیار اجتماعی است و وقتی سوت می‌زنید می‌آید. روی قلاده پلاک دارد.',
       '2027-01-01T09:00:00Z'::timestamptz - 12 * interval '1 day',
       'Iran', 'اصفهان', 'میدان نقش جهان', 32.66, 51.68,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('3610a020-576f-5b4c-9b18-611148834922', '5457023f-a644-5b45-8eec-b67350b285c9', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'CAT', 'FEMALE', '2fac3d4e-5a61-7b82-93a4-b5c6d7e8f90a', 'ناشناس', 'خاکستری',
       NULL,
       '[تست] گربه خاکستری را نزدیک زیتون‌کاران یافتیم. بسیار مهربان است و با بچه‌ها راحت است. روی گردن‌بند آبی کوچکی دارد.',
       '2027-01-01T09:00:00Z'::timestamptz - 13 * interval '1 day',
       'Iran', 'شیراز', 'زیتون‌کاران', 29.62, 52.56,
       'NEIGHBORHOOD', 'PHONE', '+989132000012', 3900000,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('b069ec0a-9603-531c-a06b-d16e7f6639f7', '41d291a9-bf08-5dee-841b-339f487d6433', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'DOG', 'MALE', 'bab340eb-391c-5e18-8e03-e47019fde0c8', 'ناشناس', 'مشکی و قهوه‌ای',
       NULL,
       '[تست] داوبرمن را نزدیک ساعی یافتیم. بسیار فرمان‌پذیر به نظر می‌رسد و وقتی صدا می‌کنید می‌آید. با دستگاه اسکنر میکروچیپ قابل بررسی است.',
       '2027-01-01T09:00:00Z'::timestamptz - 14 * interval '1 day',
       'Iran', 'تبریز', 'خیابان ساعی', 38.08, 46.32,
       'NEIGHBORHOOD', 'IN_APP', NULL, NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('422d9eba-4ff3-5921-bb1c-38ba0f3089bc', 'ab6d8f2f-86f6-5538-a0a0-3f5d72d607b3', 'c9053a9b-6734-4374-97dd-860fff091746', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       'CAT', 'UNKNOWN', '2fac3d4e-5a61-7b82-93a4-b5c6d7e8f90a', 'ناشناس', 'طلایی',
       NULL,
       '[تست] بچه‌گربه طلایی را نزدیک میدان شهید یافتیم. بسیار کوچک است و وقتی گرسنه می‌شود صدای میو می‌کند. با مادرش همراه نبود.',
       '2027-01-01T09:00:00Z'::timestamptz - 15 * interval '1 day',
       'Iran', 'رشت', 'میدان شهید', 37.31, 49.62,
       'NEIGHBORHOOD', 'PHONE', '+989132000014', NULL,
       true, false, '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-01-01T09:00:00Z', '2027-02-15T09:00:00Z', '2027-01-01T09:00:00Z',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;

COMMIT;