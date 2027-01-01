# Dev seed: 30 test Lost & Found advertisements

**Development/test data only.** Not wired into Liquibase (Liquibase is disabled
in the dev profile; schema is managed out-of-band). Regenerate with:

```bash
python3 generate_seed.py > seed_lost_found_test_data.sql
docker exec -i benji-postgres psql -U admin -d benji_db -v ON_ERROR_STOP=1 \
  < seed_lost_found_test_data.sql
```

Contents: 15 test pets (all owned by dev user `c9053a9b-6734-4374-97dd-860fff091746`)
+ 15 LOST ads + 15 FOUND ads, all `PUBLISHED` / `include_in_search=true` /
`expires_at=2027-02-15` so they appear in `GET /api/public/lost-found/ads`.

Every generated row is identifiable by:
- owner/user id `c9053a9b-6734-4374-97dd-860fff091746`
- `[تست]` marker in `animal_name` / `description`
- deterministic UUIDv5 ids (DNS namespace, prefix `benji-test-lf:`)

## Safe removal (deletes only these generated records)

```sql
DELETE FROM lost_found_advertisement WHERE user_id = 'c9053a9b-6734-4374-97dd-860fff091746'
  AND description LIKE '[تست]%';
DELETE FROM pets WHERE owner_id = 'c9053a9b-6734-4374-97dd-860fff091746'
  AND physical_description LIKE '[تست]%';
```

No images, payments, or moderation-history rows were created by this seed.