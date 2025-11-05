DROP TABLE IF EXISTS books CASCADE;

CREATE TABLE books (
  book_id INTEGER PRIMARY KEY,
  title TEXT NOT NULL,
  authors TEXT,
  average_rating DECIMAL(3, 2),
  isbn VARCHAR(20),
  isbn13 BIGINT,
  language_code VARCHAR(10),
  num_pages INTEGER,
  ratings_count INTEGER,
  text_reviews_count INTEGER,
  publication_date VARCHAR(50),
  publisher TEXT
);


COPY books(
  book_id,
  title,
  authors,
  average_rating,
  isbn,
  isbn13,
  language_code,
  num_pages,
  ratings_count,
  text_reviews_count,
  publication_date,
  publisher
)
FROM '/docker-entrypoint-initdb.d/books.csv'
DELIMITER ','
CSV HEADER;

DO $$
DECLARE
  record_count INTEGER;
BEGIN
  SELECT COUNT(*) INTO record_count FROM books;
  RAISE NOTICE 'Successfully loaded % books into the database', record_count;
END $$;
