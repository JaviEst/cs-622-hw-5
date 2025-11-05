import io.github.cdimascio.dotenv.Dotenv;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Demonstrates JDBC CRUD operations on PostgreSQL database.
 * Connects to the goodread-books database and performs Create, Read, Update, Delete operations.
 */
public class Relational {
  private Connection connection;

  /**
   * Establishes connection to PostgreSQL database using environment variables.
   *
   * @throws SQLException if connection fails
   */
  public void connect() throws SQLException {
    try {
      Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

      String host = dotenv.get("POSTGRES_HOST", "localhost");
      String port = dotenv.get("POSTGRES_PORT", "5433");
      String database = dotenv.get("POSTGRES_DB", "goodread-books");
      String user = dotenv.get("POSTGRES_USER", "admin");
      String password = dotenv.get("POSTGRES_PASSWORD", "admin1234");

      String url = String.format("jdbc:postgresql://%s:%s/%s", host, port, database);

      System.out.println("Connecting to database: " + url);
      connection = DriverManager.getConnection(url, user, password);
      System.out.println("Successfully connected to postgreSQL database");
    } catch (SQLException e) {
      System.err.println("Failed to connect to PostgreSQL: " + e.getMessage());
      throw e;
    }
  }

  /**
   * Closes the database connection.
   */
  public void disconnect() {
    if (connection != null) {
      try {
        connection.close();
        System.out.println("Database connection closed");
      } catch (SQLException e) {
        System.err.println("Error closing connection: " + e.getMessage());
      }
    }
  }

  /**
   * CREATE: Inserts a new book into the database.
   *
   * @param bookId the book ID
   * @param title the book title
   * @param authors the book authors
   * @param averageRating the average rating
   * @param isbn the ISBN
   * @param isbn13 the ISBN-13
   * @param languageCode the language code
   * @param numPages number of pages
   * @param ratingsCount ratings count
   * @param textReviewsCount text reviews count
   * @param publicationDate publication date
   * @param publisher the publisher
   * @return true if insert was successful
   */
  public boolean insertBook(int bookId, String title, String authors, double averageRating,
      String isbn, long isbn13, String languageCode, int numPages, int ratingsCount,
      int textReviewsCount, String publicationDate, String publisher) {
    String sql = "INSERT INTO books (book_id, title, authors, average_rating, isbn, isbn13, "
        + "language_code, num_pages, ratings_count, text_reviews_count, publication_date, "
        + "publisher) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
      pstmt.setInt(1, bookId);
      pstmt.setString(2, title);
      pstmt.setString(3, authors);
      pstmt.setDouble(4, averageRating);
      pstmt.setString(5, isbn);
      pstmt.setLong(6, isbn13);
      pstmt.setString(7, languageCode);
      pstmt.setInt(8, numPages);
      pstmt.setInt(9, ratingsCount);
      pstmt.setInt(10, textReviewsCount);
      pstmt.setString(11, publicationDate);
      pstmt.setString(12, publisher);

      int rowsAffected = pstmt.executeUpdate();
      System.out.println("Inserted book with ID " + bookId + ": " + rowsAffected 
          + " rows affected");
      return rowsAffected > 0;
    } catch (SQLException e) {
      System.err.println("Error inserting book: " + e.getMessage());
      return false;
    }
  }

  /**
   * READ: Selects and displays books by author.
   *
   * @param authorName the author name to search for
   */
  public void selectBooksByAuthor(String authorName) {
    String sql = "SELECT book_id, title, authors, average_rating, publisher "
        + "FROM books WHERE authors LIKE ? ORDER BY average_rating DESC LIMIT 10";

    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
      pstmt.setString(1, "%" + authorName + "%");
      ResultSet rs = pstmt.executeQuery();

      System.out.println("Books by author containing '" + authorName + "':");
      int count = 0;
      while (rs.next()) {
        count++;
        System.out.printf("%d. [ID: %d] %s by %s - Rating: %.2f - Publisher: %s%n",
            count,
            rs.getInt("book_id"),
            rs.getString("title"),
            rs.getString("authors"),
            rs.getDouble("average_rating"),
            rs.getString("publisher"));
      }

      if (count == 0) {
        System.out.println("No books found for author '" + authorName + "'");
      }
    } catch (SQLException e) {
      System.err.println("Error selecting books: " + e.getMessage());
    }
  }

  /**
   * UPDATE: Updates the rating of a book.
   *
   * @param bookId the book ID to update
   * @param newRating the new average rating
   * @return true if update was successful
   */
  public boolean updateBookRating(int bookId, double newRating) {
    String sql = "UPDATE books SET average_rating = ? WHERE book_id = ?";

    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
      pstmt.setDouble(1, newRating);
      pstmt.setInt(2, bookId);

      int rowsAffected = pstmt.executeUpdate();
      System.out.println("Updated rating for book ID " + bookId + ": " + rowsAffected 
          + " rows affected");
      return rowsAffected > 0;
    } catch (SQLException e) {
      System.err.println("Error updating book rating: " + e.getMessage());
      return false;
    }
  }

  /**
   * DELETE: Removes a book from the database.
   *
   * @param bookId the book ID to delete
   * @return true if delete was successful
   */
  public boolean deleteBook(int bookId) {
    String sql = "DELETE FROM books WHERE book_id = ?";

    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
      pstmt.setInt(1, bookId);

      int rowsAffected = pstmt.executeUpdate();
      System.out.println("Deleted book with ID " + bookId + ": " + rowsAffected 
          + " rows affected");
      return rowsAffected > 0;
    } catch (SQLException e) {
      System.err.println("Error deleting book: " + e.getMessage());
      return false;
    }
  }
}
