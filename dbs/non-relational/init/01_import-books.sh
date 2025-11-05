#!/bin/bash
# MongoDB initialization script to import books.json data
# This script runs automatically when the MongoDB container starts for the first time

echo "Waiting for MongoDB to be ready..."
until mongosh --host localhost --username "$MONGO_INITDB_ROOT_USERNAME" --password "$MONGO_INITDB_ROOT_PASSWORD" --authenticationDatabase admin --eval "db.adminCommand('ping')" > /dev/null 2>&1; do
  sleep 1
done

echo "MongoDB is ready. Importing books data..."

# Import the books.json file into the 'books' collection in the 'goodreads' database
mongoimport \
  --host localhost \
  --username "$MONGO_INITDB_ROOT_USERNAME" \
  --password "$MONGO_INITDB_ROOT_PASSWORD" \
  --authenticationDatabase admin \
  --db goodreads \
  --collection books \
  --file /docker-entrypoint-initdb.d/books.json \
  --jsonArray \
  --drop

echo "Books data import complete!"
