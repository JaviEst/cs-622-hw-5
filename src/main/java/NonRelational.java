import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import io.github.cdimascio.dotenv.Dotenv;
import org.bson.Document;

/**
 * MongoDB database operations wrapper class.
 * Provides CRUD operations for the books collection in the goodreads database.
 */
public class NonRelational {

  private MongoClient mongoClient;
  private MongoDatabase database;
  private MongoCollection<Document> booksCollection;

  /**
   * Establishes connection to MongoDB database using environment variables.
   */
  public void connect() {
    try {
      Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

      String username = dotenv.get("MONGO_INITDB_ROOT_USERNAME", "admin");
      String password = dotenv.get("MONGO_INITDB_ROOT_PASSWORD", "admin1234");
      String host = dotenv.get("MONGO_DB_HOST", "localhost");
      String port = dotenv.get("MONGO_DB_PORT", "27017");

      String connectionString = String.format(
          "mongodb://%s:%s@%s:%s",
          username, password, host, port
      );

      MongoClientSettings settings = MongoClientSettings.builder()
          .applyConnectionString(new ConnectionString(connectionString))
          .build();

      mongoClient = MongoClients.create(settings);
      database = mongoClient.getDatabase("goodreads");
      booksCollection = database.getCollection("books");

      System.out.println("Successfully connected to MongoDB");
    } catch (Exception e) {
      System.err.println("Failed to connect to MongoDB: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * Closes the MongoDB connection.
   */
  public void disconnect() {
    if (mongoClient != null) {
      mongoClient.close();
      System.out.println("\nDisconnected from MongoDB");
    }
  }

  /**
   * INSERT operation - adds a new book to the collection.
   *
   * @param bookId book identifier
   * @param title book title
   * @param authors book authors
   * @param averageRating average rating
   * @param isbn ISBN code
   * @param isbn13 ISBN13 code
   * @param languageCode language code
   * @param numPages number of pages
   * @param ratingsCount ratings count
   * @param textReviewsCount text reviews count
   * @param publicationDate publication date
   * @param publisher publisher name
   */
  public void insertBook(int bookId, String title, String authors, double averageRating,
      String isbn, long isbn13, String languageCode, int numPages,
      int ratingsCount, int textReviewsCount, String publicationDate,
      String publisher) {
    try {
      Document book = new Document("bookID", bookId)
          .append("title", title)
          .append("authors", authors)
          .append("average_rating", averageRating)
          .append("isbn", isbn)
          .append("isbn13", isbn13)
          .append("language_code", languageCode)
          .append("num_pages", numPages)
          .append("ratings_count", ratingsCount)
          .append("text_reviews_count", textReviewsCount)
          .append("publication_date", publicationDate)
          .append("publisher", publisher);

      booksCollection.insertOne(book);
      System.out.printf("Book inserted successfully! ID: %d, Title: %s%n", bookId, title);

    } catch (Exception e) {
      System.err.println("Error inserting book: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * SELECT operation - finds and displays books by author.
   *
   * @param author author name to search for
   */
  public void selectBooksByAuthor(String author) {
    try {
      System.out.printf("Searching for books by author containing: %s%n", author);

      long count = booksCollection.countDocuments(
          Filters.regex("authors", author, "i")
      );

      System.out.printf("Found %d book(s)%n", count);

      booksCollection.find(Filters.regex("authors", author, "i"))
          .limit(5)
          .forEach(doc -> {
            System.out.printf("  - [%d] %s by %s (Rating: %.2f)%n",
                doc.getInteger("bookID"),
                doc.getString("title"),
                doc.getString("authors"),
                doc.getDouble("average_rating"));
          });

      if (count > 5) {
        System.out.printf("  ... and %d more%n", count - 5);
      }

    } catch (Exception e) {
      System.err.println("Error selecting books: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * UPDATE operation - updates the rating of a book.
   *
   * @param bookId book identifier
   * @param newRating new average rating
   */
  public void updateBookRating(int bookId, double newRating) {
    try {
      Document result = booksCollection.findOneAndUpdate(
          Filters.eq("bookID", bookId),
          Updates.set("average_rating", newRating)
      );

      if (result != null) {
        System.out.printf("Book rating updated successfully! ID: %d, New Rating: %.2f%n",
            bookId, newRating);
      } else {
        System.out.printf("Book with ID %d not found%n", bookId);
      }

    } catch (Exception e) {
      System.err.println("Error updating book: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * DELETE operation - removes a book from the collection.
   *
   * @param bookId book identifier
   */
  public void deleteBook(int bookId) {
    try {
      Document result = booksCollection.findOneAndDelete(
          Filters.eq("bookID", bookId)
      );

      if (result != null) {
        System.out.printf("Book deleted successfully! ID: %d, Title: %s%n",
            bookId, result.getString("title"));
      } else {
        System.out.printf("Book with ID %d not found%n", bookId);
      }

    } catch (Exception e) {
      System.err.println("Error deleting book: " + e.getMessage());
      e.printStackTrace();
    }
  }
}

