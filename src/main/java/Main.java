import java.sql.SQLException;

/**
 * Demonstrates database operations for both relational and non-relational databases.
 */
public class Main {

  /**
   * Demonstrates relational database operations using PostgreSQL and JDBC.
   */
  public static void demonstrateRelationalDatabase() {
    System.out.println("=".repeat(60));
    System.out.println("RELATIONAL DATABASE DEMO - PostgreSQL");
    System.out.println("=".repeat(60));

    Relational db = new Relational();

    try {
      db.connect();

      System.out.println("\n--- CREATE Operation ---");
      db.insertBook(
          99999,
          "Test Book: Java Programming",
          "John Doe/Jane Smith",
          4.75,
          "1234567890",
          9781234567890L,
          "eng",
          500,
          1000,
          50,
          "11/5/2025",
          "Test Publisher"
      );

      System.out.println("\n--- READ Operation ---");
      db.selectBooksByAuthor("J.K. Rowling");

      System.out.println("\n--- UPDATE Operation ---");
      db.updateBookRating(99999, 4.85);

      db.selectBooksByAuthor("John Doe");

      System.out.println("\n--- DELETE Operation ---");
      db.deleteBook(99999);

    } catch (SQLException e) {
      System.err.println("Database error: " + e.getMessage());
      e.printStackTrace();
    } finally {
      db.disconnect();
    }
  }

  /**
   * Demonstrates non-relational database operations using MongoDB.
   */
  public static void demonstrateNonRelationalDatabase() {
    System.out.println("\n");
    System.out.println("=".repeat(60));
    System.out.println("NON-RELATIONAL DATABASE DEMO - MongoDB");
    System.out.println("=".repeat(60));

    NonRelational db = new NonRelational();

    try {
      db.connect();

      System.out.println("\n--- CREATE Operation ---");
      db.insertBook(
          99999,
          "Test Book: MongoDB in Action",
          "John Doe/Jane Smith",
          4.75,
          "1234567890",
          9781234567890L,
          "eng",
          500,
          1000,
          50,
          "11/5/2025",
          "Test Publisher"
      );

      System.out.println("\n--- READ Operation ---");
      db.selectBooksByAuthor("J.K. Rowling");

      System.out.println("\n--- UPDATE Operation ---");
      db.updateBookRating(99999, 4.85);

      db.selectBooksByAuthor("John Doe");

      System.out.println("\n--- DELETE Operation ---");
      db.deleteBook(99999);

    } catch (Exception e) {
      System.err.println("Database error: " + e.getMessage());
      e.printStackTrace();
    } finally {
      db.disconnect();
    }
  }

  /**
   * Main method - entry point of the application.
   *
   * @param args command line arguments (not used)
   */
  public static void main(String[] args) {
    System.out.println("CS-622 Homework 5 - Database Operations Demo");
    System.out.println("");

    demonstrateRelationalDatabase();
    demonstrateNonRelationalDatabase();

    System.out.println("\n");
    System.out.println("Demo completed successfully!");
  }
}

