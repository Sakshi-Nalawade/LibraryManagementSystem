import java.sql.*;
import javax.swing.JOptionPane;

public class DatabaseConnection {
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String USER = "sakshi";
    private static final String PASSWORD = "123";
    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("oracle.jdbc.driver.OracleDriver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
            return connection;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Database Connection Error: " + e.getMessage());
            return null;
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Book operations
    public static boolean addBook(String bookId, String title, String author, String category, int quantity) {
        try {
            String query = "INSERT INTO books (book_id, title, author, category, quantity, available) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = getConnection().prepareStatement(query);
            pst.setString(1, bookId);
            pst.setString(2, title);
            pst.setString(3, author);
            pst.setString(4, category);
            pst.setInt(5, quantity);
            pst.setInt(6, quantity);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding book: " + e.getMessage());
            return false;
        }
    }

    public static ResultSet getAllBooks() {
        try {
            String query = "SELECT * FROM books";
            Statement st = getConnection().createStatement();
            return st.executeQuery(query);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error fetching books: " + e.getMessage());
            return null;
        }
    }

    // Issue operations
    public static boolean issueBook(String bookId, String memberId, String issueDate, String returnDate) {
        try {
            // First check if book exists and is available
            String checkQuery = "SELECT available FROM books WHERE book_id = ?";
            PreparedStatement checkSt = getConnection().prepareStatement(checkQuery);
            checkSt.setString(1, bookId);
            ResultSet rs = checkSt.executeQuery();
            
            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, "Error: Book ID " + bookId + " does not exist!");
                return false;
            }
            
            int available = rs.getInt("available");
            if (available <= 0) {
                JOptionPane.showMessageDialog(null, "Error: Book is not available for issue. Available copies: " + available);
                return false;
            }
            
            // Check if member exists
            String memberQuery = "SELECT member_id FROM members WHERE member_id = ?";
            PreparedStatement memberSt = getConnection().prepareStatement(memberQuery);
            memberSt.setString(1, memberId);
            ResultSet memberRs = memberSt.executeQuery();
            
            if (!memberRs.next()) {
                JOptionPane.showMessageDialog(null, "Error: Member ID " + memberId + " does not exist!");
                return false;
            }
            
            // Begin transaction
            getConnection().setAutoCommit(false);
            
            try {
                // Insert issue record with proper date formatting
                String issueQuery = "INSERT INTO ISSUES (ISSUE_ID, BOOK_ID, MEMBER_ID, ISSUE_DATE, RETURN_DATE, STATUS) " +
                                  "VALUES (issue_seq.NEXTVAL, ?, ?, TO_DATE(?, 'YYYY-MM-DD'), TO_DATE(?, 'YYYY-MM-DD'), ?)";
                PreparedStatement issueSt = getConnection().prepareStatement(issueQuery);
                issueSt.setString(1, bookId);
                issueSt.setString(2, memberId);
                issueSt.setString(3, issueDate);
                issueSt.setString(4, returnDate);
                issueSt.setString(5, "Issued");
                
                // Update book availability
                String updateQuery = "UPDATE books SET available = available - 1 WHERE book_id = ?";
                PreparedStatement updateSt = getConnection().prepareStatement(updateQuery);
                updateSt.setString(1, bookId);
                
                int issueResult = issueSt.executeUpdate();
                int updateResult = updateSt.executeUpdate();
                
                if (issueResult > 0 && updateResult > 0) {
                    getConnection().commit();
                    getConnection().setAutoCommit(true);
                    return true;
                } else {
                    getConnection().rollback();
                    getConnection().setAutoCommit(true);
                    JOptionPane.showMessageDialog(null, "Error: Failed to update book availability or create issue record.");
                    return false;
                }
            } catch (SQLException e) {
                getConnection().rollback();
                getConnection().setAutoCommit(true);
                if (e.getMessage().contains("ORA-01861")) {
                    JOptionPane.showMessageDialog(null, "Error: Invalid date format. Please use YYYY-MM-DD format.");
                } else if (e.getMessage().contains("ORA-02291")) {
                    JOptionPane.showMessageDialog(null, "Error: Referential integrity violation. Please check if book and member IDs exist.");
                } else {
                    JOptionPane.showMessageDialog(null, "Error issuing book: " + e.getMessage());
                }
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage());
            return false;
        }
    }

    public static boolean returnBook(String bookId, String memberId, String returnDate) {
        try {
            // Begin transaction
            getConnection().setAutoCommit(false);
            
            // Update issue status with proper date formatting
            String issueQuery = "UPDATE issues SET status = 'Returned', actual_return_date = TO_DATE(?, 'YYYY-MM-DD') " +
                              "WHERE book_id = ? AND member_id = ? AND status = 'Issued'";
            PreparedStatement issueSt = getConnection().prepareStatement(issueQuery);
            issueSt.setString(1, returnDate);
            issueSt.setString(2, bookId);
            issueSt.setString(3, memberId);
            
            // Update book availability
            String updateQuery = "UPDATE books SET available = available + 1 WHERE book_id = ?";
            PreparedStatement updateSt = getConnection().prepareStatement(updateQuery);
            updateSt.setString(1, bookId);
            
            int issueResult = issueSt.executeUpdate();
            int updateResult = updateSt.executeUpdate();
            
            if (issueResult > 0 && updateResult > 0) {
                getConnection().commit();
                return true;
            } else {
                getConnection().rollback();
                return false;
            }
        } catch (SQLException e) {
            try {
                getConnection().rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(null, "Error returning book: " + e.getMessage());
            return false;
        } finally {
            try {
                getConnection().setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static ResultSet getAllIssues() {
        try {
            String query = "SELECT * FROM issues";
            Statement st = getConnection().createStatement();
            return st.executeQuery(query);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error fetching issues: " + e.getMessage());
            return null;
        }
    }

    public static ResultSet getAllMembers() {
        try {
            String query = "SELECT * FROM members";
            Statement st = getConnection().createStatement();
            return st.executeQuery(query);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error fetching members: " + e.getMessage());
            return null;
        }
    }
} 