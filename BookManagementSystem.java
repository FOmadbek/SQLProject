import java.sql.*;
import java.util.Scanner;

public class BookManagementSystem {
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println("=== Book Management System ===");
        
        while (true) {
            showMenu();
            int choice = getIntInput("Enter choice: ");
            
            switch (choice) {
                case 1 -> addNewBook();
                case 2 -> searchBooks();
                case 3 -> borrowBook();
                case 4 -> returnBook();
                case 5 -> addNewReader();
                case 6 -> searchReaders();
                case 7 -> viewOverdueBooks();
                case 8 -> generateReport();
                case 0 -> {
                    System.out.println("Exiting...");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
    
    private static void showMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Add New Book");
        System.out.println("2. Search Books");
        System.out.println("3. Borrow Book");
        System.out.println("4. Return Book");
        System.out.println("5. Add New Reader");
        System.out.println("6. Search Readers");
        System.out.println("7. View Overdue Books");
        System.out.println("8. Generate Report");
        System.out.println("0. Exit");
    }
    
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Invalid input. " + prompt);
            scanner.next();
        }
        return scanner.nextInt();
    }
    
    // Example method: Add New Book
    private static void addNewBook() {
        System.out.println("\n--- Add New Book ---");
        scanner.nextLine(); // Consume newline
        
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        
        System.out.print("Title: ");
        String title = scanner.nextLine();
        
        System.out.print("Author: ");
        String author = scanner.nextLine();
        
        System.out.print("Publisher: ");
        String publisher = scanner.nextLine();
        
        System.out.print("Category: ");
        String category = scanner.nextLine();
        
        System.out.print("Price: ");
        double price = scanner.nextDouble();
        
        System.out.print("Number of copies: ");
        int copies = scanner.nextInt();
        scanner.nextLine(); // Consume newline
        
        String sql = "INSERT INTO BookISBN (ISBN, Title, Author, Publisher, Category, Price, TotalCopies, AvailableCopies) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, isbn);
            pstmt.setString(2, title);
            pstmt.setString(3, author);
            pstmt.setString(4, publisher);
            pstmt.setString(5, category);
            pstmt.setDouble(6, price);
            pstmt.setInt(7, copies);
            pstmt.setInt(8, copies); // Initially all copies available
            
            int rows = pstmt.executeUpdate();
            System.out.println(rows + " book(s) added successfully!");
            
            // Also add individual book copies
            addBookCopies(conn, isbn, copies);
            
        } catch (SQLException e) {
            System.err.println("Error adding book: " + e.getMessage());
        }
    }
    
    private static void addBookCopies(Connection conn, String isbn, int copies) throws SQLException {
        String sql = "INSERT INTO BookCopy (ISBN, BookNumber) VALUES (?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 1; i <= copies; i++) {
                String bookNumber = isbn.substring(0, Math.min(isbn.length(), 8)) + "-" + String.format("%03d", i);
                pstmt.setString(1, isbn);
                pstmt.setString(2, bookNumber);
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            System.out.println(copies + " book copies added.");
        }
    }
    
    // Example method: Search Books
    private static void searchBooks() {
        System.out.println("\n--- Search Books ---");
        scanner.nextLine(); // Consume newline
        
        System.out.print("Search by (1) Title, (2) Author, (3) ISBN, (4) All: ");
        int searchType = scanner.nextInt();
        scanner.nextLine(); // Consume newline
        
        System.out.print("Enter search term: ");
        String searchTerm = scanner.nextLine();
        
        String sql = "";
        switch (searchType) {
            case 1 -> sql = "SELECT * FROM BookISBN WHERE Title LIKE ?";
            case 2 -> sql = "SELECT * FROM BookISBN WHERE Author LIKE ?";
            case 3 -> sql = "SELECT * FROM BookISBN WHERE ISBN LIKE ?";
            case 4 -> sql = "SELECT * FROM BookISBN WHERE Title LIKE ? OR Author LIKE ? OR ISBN LIKE ?";
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (searchType == 4) {
                pstmt.setString(1, "%" + searchTerm + "%");
                pstmt.setString(2, "%" + searchTerm + "%");
                pstmt.setString(3, "%" + searchTerm + "%");
            } else {
                pstmt.setString(1, "%" + searchTerm + "%");
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            System.out.println("\nSearch Results:");
            System.out.println("---------------------------------------------------------------------------------------------------");
            System.out.printf("%-20s %-30s %-25s %-15s %-10s %-10s\n", 
                "ISBN", "Title", "Author", "Category", "Total", "Available");
            System.out.println("---------------------------------------------------------------------------------------------------");
            
            int count = 0;
            while (rs.next()) {
                System.out.printf("%-20s %-30s %-25s %-15s %-10d %-10d\n",
                    rs.getString("ISBN"),
                    rs.getString("Title").length() > 30 ? rs.getString("Title").substring(0, 27) + "..." : rs.getString("Title"),
                    rs.getString("Author").length() > 25 ? rs.getString("Author").substring(0, 22) + "..." : rs.getString("Author"),
                    rs.getString("Category"),
                    rs.getInt("TotalCopies"),
                    rs.getInt("AvailableCopies"));
                count++;
            }
            
            if (count == 0) {
                System.out.println("No books found.");
            } else {
                System.out.println("Found " + count + " book(s).");
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching books: " + e.getMessage());
        }
    }
    
    // Example method: Borrow Book
    private static void borrowBook() {
        System.out.println("\n--- Borrow Book ---");
        scanner.nextLine(); // Consume newline
        
        System.out.print("Reader Card Number: ");
        String cardNumber = scanner.nextLine();
        
        System.out.print("Book Number to borrow: ");
        String bookNumber = scanner.nextLine();
        
        // First check if book is available
        String checkSql = "SELECT bc.BookID FROM BookCopy bc " +
                         "INNER JOIN BookISBN bi ON bc.ISBN = bi.ISBN " +
                         "WHERE bc.BookNumber = ? AND bc.IsAvailable = 1";
        
        // Borrowing SQL
        String borrowSql = "INSERT INTO BorrowRecord (CardNumber, BookID, BorrowDate) VALUES (?, ?, GETDATE())";
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Start transaction
            
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, bookNumber);
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.next()) {
                    int bookID = rs.getInt("BookID");
                    
                    // Execute borrowing
                    try (PreparedStatement borrowStmt = conn.prepareStatement(borrowSql)) {
                        borrowStmt.setString(1, cardNumber);
                        borrowStmt.setInt(2, bookID);
                        
                        int rows = borrowStmt.executeUpdate();
                        if (rows > 0) {
                            conn.commit();
                            System.out.println("Book borrowed successfully!");
                            System.out.println("Book ID: " + bookID);
                            System.out.println("Borrow date: " + new java.util.Date());
                        }
                    }
                } else {
                    System.out.println("Book not available or doesn't exist.");
                    conn.rollback();
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
            
        } catch (SQLException e) {
            System.err.println("Error borrowing book: " + e.getMessage());
        }
    }
    
    // More methods can be added similarly...
    
    private static void returnBook() {
        System.out.println("\n--- Return Book ---");
        // Implement return logic using UPDATE on BorrowRecord
    }
    
    private static void addNewReader() {
        System.out.println("\n--- Add New Reader ---");
        // Implement reader registration
    }
    
    private static void searchReaders() {
        System.out.println("\n--- Search Readers ---");
        // Call the stored procedure sp_SearchReaders
	scanner.nextLine();
    
    	System.out.print("Enter reader name (or leave empty for all): ");
    	String name = scanner.nextLine();
    
    	String sql = "SELECT * FROM Reader WHERE Name LIKE ?";
    
    	try (Connection conn = DatabaseConnection.getConnection();
        	 PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        	pstmt.setString(1, "%" + name + "%");
        	ResultSet rs = pstmt.executeQuery();
        
        	System.out.println("\nReaders Found:");
        	System.out.println("---------------------------------------------------------------------------------------------------");
        	System.out.printf("%-15s %-20s %-10s %-15s %-10s\n", 
            	"Card Number", "Name", "Department", "Phone", "Borrowed");
        	System.out.println("---------------------------------------------------------------------------------------------------");
        
        	int count = 0;
        	while (rs.next()) {
            	System.out.printf("%-15s %-20s %-10s %-15s %-10d\n",
                	rs.getString("CardNumber"),
                	rs.getString("Name"),
                	rs.getString("Department"),
               		rs.getString("Phone"),
                	rs.getInt("BorrowedCount"));
            	count++;
       		}
        
        	if (count == 0) {
            	System.out.println("No readers found.");
        	}
        
    	} catch (SQLException e) {
        	System.err.println("Error searching readers: " + e.getMessage());
    	}
    }
    
    private static void viewOverdueBooks() {
       	System.out.println("\n--- Overdue Books ---");
        // Query the vw_OverdueBooks view
    }
    
    private static void generateReport() {
        System.out.println("\n--- Generate Report ---");
        // Call sp_CountBorrowingsByCategory
    }
}
