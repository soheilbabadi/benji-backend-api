#!/usr/bin/env python3
"""Generate the idempotent dev seed SQL for 30 test Lost & Found ads.

Deterministic UUIDv5 ids (DNS namespace) make reruns no-ops via ON CONFLICT
DO NOTHING. Run with: python3 generate_seed.py > seed_lost_found_test_data.sql
"""
import json
import uuid

NS = uuid.UUID("6ba7b810-9dad-11d1-80b0-00c04fd430c8")  # DNS namespace


def uid(kind: str, name: str) -> str:
    return str(uuid.uuid5(NS, f"benji-test-lf:{kind}:{name}"))


# Real breed ids from the breeds table (verified against dev DB).
BREED_IDS = {
    "Golden Retriever": "f9a79955-8e62-5eac-aa2b-7727ba9ac49b",
    "Labrador Retriever": "116e3282-340f-5005-8d12-652c24277c13",
    "Doberman Pinscher": "bab340eb-391c-5e18-8e03-e47019fde0c8",
    "Beagle": "1c9d7727-d606-506c-bcb6-48e2f7c398ad",
    "Shih Tzu": "6a237322-898d-5160-8390-6f26deb161ed",
    "Mixed": "0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8",
}
# CAT sentinels available in breeds table
CAT_BREED_IDS = {
    "Mixed": "2fac3d4e-5a61-7b82-93a4-b5c6d7e8f90a",
    "Unknown": "3ebd4e5f-6b72-8c93-a4b5-c6d7e8f90a1b",
}

OWNER_ID = "c9053a9b-6734-4374-97dd-860fff091746"  # existing dev user (babadishyl@gmail.com)
NOW = "2027-01-01T09:00:00Z"
EXPIRES = "2027-02-15T09:00:00Z"  # well in the future -> visible in public search

pets = json.load(open("/tmp/benji-seed/pets_lost.json"))
found = json.load(open("/tmp/benji-seed/ads_found.json"))

lines = []
lines.append("-- Dev/test seed: 15 test pets + 15 LOST ads + 15 FOUND ads.")
lines.append("-- Idempotent: deterministic UUIDv5 ids + ON CONFLICT DO NOTHING.")
lines.append("-- Test-data marker: every generated row has user_id/owner_id of the")
lines.append("-- dedicated dev user and descriptions contain the [تست] marker.")
lines.append("BEGIN;")
lines.append("")

# ---- pets (only for LOST ads; FOUND ads never reference pets) ----
lines.append("-- 15 test pets, each owned by the existing dev user.")
for i, p in enumerate(pets):
    pet_id = uid("pet", p["name"])
    breed = BREED_IDS.get(p["breed"]) or CAT_BREED_IDS.get(p["breed"])
    breed_sql = f"'{breed}'" if breed else "NULL"
    chip = f"'{p['microchip']}'" if p.get("microchip") else "NULL"
    lines.append(
        f"""INSERT INTO pets (id, owner_id, name, species, sex, status, color, breed_id,
       city, microchip_number, physical_description, created_at, updated_at, lost_at)
VALUES ('{pet_id}', '{OWNER_ID}', '{p['name']}', '{p['species']}', '{p['sex']}', 'LOST',
       '{p['color']}', {breed_sql}, '{p['city']}', {chip},
       '[تست] {p["desc"]}', '{NOW}', '{NOW}', '{NOW}'::timestamptz - {i + 1} * interval '1 day')
ON CONFLICT (id) DO NOTHING;"""
    )
lines.append("")

# ---- LOST advertisements ----
lines.append("-- 15 LOST advertisements: published test records (dev seeding, no payments).")
for i, p in enumerate(pets):
    pet_id = uid("pet", p["name"])
    ad_id = uid("ad-lost", p["name"])
    public_id = uid("pub-lost", p["name"])
    reward = f"{(i + 1) * 500000}" if i % 3 == 0 else "NULL"
    contact = f"+98912{1000000 + i:07d}" if i % 2 == 0 else "IN_APP"
    if contact == "IN_APP":
        contact_sql, phone_sql = "'IN_APP'", "NULL"
    else:
        contact_sql, phone_sql = "'PHONE'", f"'{contact}'"
    breed = BREED_IDS.get(p["breed"]) or CAT_BREED_IDS.get(p["breed"])
    breed_sql = f"'{breed}'" if breed else "NULL"
    lines.append(
        f"""INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('{ad_id}', '{public_id}', '{OWNER_ID}', '{pet_id}',
       'LOST', 'PUBLISHED', 'PUBLISHED', NULL,
       '{p['species']}', '{p['sex']}', {breed_sql}, '[تست] {p["name"]}', '{p['color']}',
       NULL,
       '[تست] {p["desc"]}',
       '{NOW}'::timestamptz - {i + 1} * interval '1 day',
       'Iran', '{p['city']}', '{p['area']}', {p['lat']}, {p['lon']},
       'NEIGHBORHOOD', {contact_sql}, {phone_sql}, {reward},
       true, false, '{NOW}', '{NOW}', '{NOW}', '{EXPIRES}', '{NOW}',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;"""
    )
lines.append("")

# ---- FOUND advertisements ----
lines.append("-- 15 FOUND advertisements: published test records (dev seeding, no payments).")
for i, f in enumerate(found):
    ad_id = uid("ad-found", f["city"] + f["area"] + str(i))
    public_id = uid("pub-found", f["city"] + f["area"] + str(i))
    reward = f"{(i + 1) * 300000}" if i % 4 == 0 else "NULL"
    breed = CAT_BREED_IDS.get(f["breed"]) if f["species"] == "CAT" else BREED_IDS.get(f["breed"])
    breed_sql = f"'{breed}'" if breed else "NULL"
    contact = "+98913{0:07d}".format(2000000 + i) if i % 2 == 0 else "IN_APP"
    if contact == "IN_APP":
        contact_sql, phone_sql = "'IN_APP'", "NULL"
    else:
        contact_sql, phone_sql = "'PHONE'", f"'{contact}'"
    lines.append(
        f"""INSERT INTO lost_found_advertisement (id, public_id, user_id, pet_id,
       advertisement_type, status, lost_lifecycle_status, found_lifecycle_status,
       species, sex, breed_id, animal_name, color, distinguishing_characteristics,
       description, incident_at, country, city, area, latitude, longitude,
       location_precision, contact_method, contact_phone_e164, reward_amount_irr,
       include_in_search, auto_created, created_at, updated_at, published_at, expires_at,
       approved_at, payment_deadline_at, version)
VALUES ('{ad_id}', '{public_id}', '{OWNER_ID}', NULL,
       'FOUND', 'PUBLISHED', NULL, 'PUBLISHED',
       '{f['species']}', '{f['sex']}', {breed_sql}, '{f["name"]}', '{f["color"]}',
       NULL,
       '[تست] {f["desc"]}',
       '{NOW}'::timestamptz - {i + 1} * interval '1 day',
       'Iran', '{f['city']}', '{f['area']}', {f['lat']}, {f['lon']},
       'NEIGHBORHOOD', {contact_sql}, {phone_sql}, {reward},
       true, false, '{NOW}', '{NOW}', '{NOW}', '{EXPIRES}', '{NOW}',
       NULL, 0)
ON CONFLICT (id) DO NOTHING;"""
    )

lines.append("")
lines.append("COMMIT;")

open("/tmp/benji-seed/seed_lost_found_test_data.sql", "w").write("\n".join(lines))
print("written:", len(lines), "lines")