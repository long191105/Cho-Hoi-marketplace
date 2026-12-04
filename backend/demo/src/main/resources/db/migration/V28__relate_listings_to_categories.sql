ALTER TABLE listings
    ADD COLUMN category_id BIGINT;

INSERT INTO categories (name, slug, active)
SELECT legacy.name,
       'legacy-listing-category-' || md5(lower(legacy.name)),
       TRUE
FROM (
    SELECT min(coalesce(nullif(trim(category), ''), 'Khác')) AS name
    FROM listings
    GROUP BY lower(coalesce(nullif(trim(category), ''), 'Khác'))
) legacy
WHERE NOT EXISTS (
    SELECT 1
    FROM categories category
    WHERE lower(trim(category.name)) = lower(legacy.name)
);

UPDATE listings listing
SET category_id = (
    SELECT category.id
    FROM categories category
    WHERE lower(trim(category.name)) = lower(coalesce(nullif(trim(listing.category), ''), 'Khác'))
    ORDER BY category.id
    LIMIT 1
);

ALTER TABLE listings
    ALTER COLUMN category_id SET NOT NULL,
    ADD CONSTRAINT fk_listings_category
        FOREIGN KEY (category_id) REFERENCES categories (id);

DROP INDEX IF EXISTS idx_listings_category;

ALTER TABLE listings
    DROP COLUMN category;

CREATE INDEX idx_listings_category ON listings (category_id);
