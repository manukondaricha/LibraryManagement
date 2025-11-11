package richa.prototype.controller;


import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import richa.prototype.model.Book;
import richa.prototype.model.Student;
import richa.prototype.model.StudentBook;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.*;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import richa.prototype.model.Book;
import richa.prototype.model.Student;
import richa.prototype.model.StudentBook;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/records")
public class RecordController {


    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Create a new student-book record (check-in/out)
    @PostMapping("/student-book")
    public StudentBook createRecord(@RequestBody StudentBook studentBook) {
        String sql = "INSERT INTO student_book (book_id,  created_at) VALUES (?, ?, ?)";
        jdbcTemplate.update(
                sql,
                studentBook.getBookId(),
                Timestamp.valueOf(LocalDateTime.now())
        );
        return studentBook;
    }

    // Create a new student-book record (check-in/out)

    @PostConstruct
    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS STUDENT (" +
                "id LONG PRIMARY KEY AUTO_INCREMENT," +
                "name VARCHAR(255) NOT NULL," +
                "section VARCHAR(255) NOT NULL" +
                ")";
        String sql2 = "CREATE TABLE IF NOT EXISTS BOOK (" +
                "id LONG PRIMARY KEY AUTO_INCREMENT," +
                "name VARCHAR(255) NOT NULL," +
                "book_arrival_date DATE" + // Using DATE type for LocalDate
                ")";

        String sql3 = "CREATE TABLE IF NOT EXISTS STUDENT_BOOK (" +
                "student_id LONG NOT NULL," +
                "book_id LONG NOT NULL," +
                "checkin_date DATE NOT NULL," +
                "checkout_date DATE," + // Checkout date might be null initially
                "PRIMARY KEY (student_id, book_id, checkin_date)," + // Composite primary key
                "FOREIGN KEY (student_id) REFERENCES STUDENT(id) ON DELETE CASCADE," +
                "FOREIGN KEY (book_id) REFERENCES BOOK(id) ON DELETE CASCADE" +
                ")";

        try {
            jdbcTemplate.execute(sql);
            jdbcTemplate.execute(sql2);
            jdbcTemplate.execute(sql3);
            System.out.println("STUDENT table created successfully.");
            System.out.println("BOOK table created successfully.");
            System.out.println("STUDENTBOOK table created successfully.");
        } catch (Exception e) {
            System.err.println("Error creating STUDENT table: " + e.getMessage());
        }
    }

    // Create a new student-book record (check-in/out)
    @PostMapping("/students")
    public Student createRecord(@RequestBody Student student) {
        String sql = "INSERT INTO STUDENT (name, section) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        // Use the update method that accepts a PreparedStatementCreator and a KeyHolder
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, student.getName());
            ps.setString(2, student.getSection());
            return ps;
        }, keyHolder);

        // Retrieve the generated ID and set it back into the student object
        // The ID column is of type LONG
        if (keyHolder.getKey() != null) {
            student.setId(keyHolder.getKey().longValue());
        }

        // Now the returned student object has the database-generated ID
        return student;
    }

    // Create a new student-book record (check-in/out)
    @GetMapping("/students")
    public List<Student> getRecord() {
        String sql = "select * from student";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Student.class));
    }

    // Create a new student-book record (check-in/out)
    @PostMapping("/books")
    public Book createBook(@RequestBody Book book) {
        String sql = "INSERT INTO BOOK (name, book_arrival_date) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, book.getName());

            // Check if the bookArrivalDate is provided in the request
            LocalDate arrivalDate = book.getBookArrivalDate();

            if (arrivalDate == null) {
                // If not provided, use the current system date
                arrivalDate = LocalDate.now();
                // Optionally, update the book object with the date we are using
                book.setBookArrivalDate(arrivalDate);
            }

            // Convert LocalDate to java.sql.Date for PreparedStatement compatibility
            ps.setDate(2, Date.valueOf(arrivalDate));

            return ps;
        }, keyHolder);

        // Retrieve the generated ID and set it back into the book object
        if (keyHolder.getKey() != null) {
            book.setId(keyHolder.getKey().longValue());
        }

        return book;
    }


    // Delete a student by ID
    @DeleteMapping("/students/{studentId}")
    public void deleteStudent(@PathVariable Long studentId) {

        // Note: Due to foreign key constraints in STUDENT_BOOK table,
        // you might need to handle those records first (e.g., delete them,
        // or configure 'ON DELETE CASCADE' in your table definition).
        // The current implementation assumes you handle foreign key issues.

        String sql = "DELETE FROM STUDENT WHERE id = ?";

        int rowsAffected = jdbcTemplate.update(sql, studentId);

        if (rowsAffected == 0) {
            // If no rows were deleted, the student ID probably doesn't exist
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student with ID " + studentId + " not found."
            );
        }
    }

    @DeleteMapping("/books/{bookId}")
    public void deleteBook(@PathVariable Long bookId) {

        // Similar to the student deletion, you must handle foreign key constraints.
        // The BOOK table is referenced by the STUDENT_BOOK table.

        String sql = "DELETE FROM BOOK WHERE id = ?";

        int rowsAffected = jdbcTemplate.update(sql, bookId);

        if (rowsAffected == 0) {
            // If no rows were deleted, the book ID probably doesn't exist
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Book with ID " + bookId + " not found."
            );
        }

        // Returns a 200 OK status on success
    }

    // Delete a student-book record by studentId and bookId
    @DeleteMapping("/student-book")
    public void deleteStudentBook(@RequestParam Long studentId, @RequestParam Long bookId) {
        // Implementation: delete entry from student-book table
    }

// In src/main/java/richa/prototype/controller/RecordController.java
@PostMapping("/student-checkin/{studentId}/{bookId}")
public StudentBook checkInBook(
        @PathVariable Long studentId,
        @PathVariable Long bookId,
        @RequestBody(required = false) StudentBook studentBookRequest) {

    // --- 1. Validation Check: Ensure no open loan exists ---
    String validationSql = "SELECT COUNT(*) FROM STUDENT_BOOK WHERE book_id = ? AND checkout_date IS  NULL";

    Integer openLoansCount = jdbcTemplate.queryForObject(validationSql, Integer.class, bookId);

    if (openLoansCount != null && openLoansCount > 0) {
        // If an active loan exists, reject the request and return an HTTP 409 Conflict status
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "This book is already checked in by the student and has not been returned yet."
        );
    }

    // --- 2. Proceed with Insertion if validation passes ---
    LocalDate checkinDate = LocalDate.now();

    if (studentBookRequest != null && studentBookRequest.getCheckinDate() != null) {
        checkinDate = studentBookRequest.getCheckinDate();
    }

    String insertSql = "INSERT INTO STUDENT_BOOK (student_id, book_id, checkin_date, checkout_date) VALUES (?, ?, ?, NULL)";

    jdbcTemplate.update(
            insertSql,
            studentId,
            bookId,
            Date.valueOf(checkinDate)
    );

    // Prepare the response object
    StudentBook response = new StudentBook();
    response.setStudentId(studentId);
    response.setBookId(bookId);
    response.setCheckinDate(checkinDate);

    return response;
}


    @PutMapping("/student-checkout/{studentId}/{bookId}")
    public StudentBook checkOutBook(
            @PathVariable Long studentId,
            @PathVariable Long bookId,
            @RequestBody(required = false) StudentBook studentBookRequest) {

        LocalDate checkoutDate = LocalDate.now();

        // Use the date from the request body if provided
        if (studentBookRequest != null && studentBookRequest.getCheckoutDate() != null) {
            checkoutDate = studentBookRequest.getCheckoutDate();
        }

        // Convert LocalDate to java.sql.Date
        Date checkoutSqlDate = Date.valueOf(checkoutDate);

        // SQL: Update the *active* borrowing record.
        // The WHERE clause guarantees the record:
        // 1. Matches the student and book IDs.
        // 2. Has a non-null checkin_date (guaranteed by DB schema definition).
        // 3. Does not yet have a checkout_date (IS NULL).
        String sql = "UPDATE STUDENT_BOOK SET checkout_date = ? " +
                "WHERE student_id = ? AND book_id = ? AND checkout_date IS NULL";

        int rowsAffected = jdbcTemplate.update(
                sql,
                checkoutSqlDate,
                studentId,
                bookId
        );

        if (rowsAffected == 0) {
            System.out.println("Warning: Could not check out book. Either the book wasn't checked in, or it's already checked out.");
            // In a real application, you'd likely throw an HTTP 404 Not Found or 409 Conflict error here.
        }

        // Prepare the response object
        StudentBook response = new StudentBook();
        response.setStudentId(studentId);
        response.setBookId(bookId);
        response.setCheckoutDate(checkoutDate);

        return response;
    }
    // Search for books (optionally by name)
    @GetMapping("/books")
    public List<Book> searchBooks(@RequestParam(required = false) String name) {

        StringBuilder sql = new StringBuilder("SELECT id, name, book_arrival_date AS bookArrivalDate FROM BOOK");
        List<Object> params = new ArrayList<>();

        if (name != null && !name.isEmpty()) {
            sql.append(" WHERE name LIKE ?");
            // Use %name% for partial matching
            params.add("%" + name + "%");
        }

        // Use the query method with the BeanPropertyRowMapper
        // Note: We use 'bookArrivalDate' as the alias in the SELECT clause
        // to match the field name in the Book Java class for automatic mapping.
        return jdbcTemplate.query(
                sql.toString(),
                params.toArray(),
                new BeanPropertyRowMapper<>(Book.class)
        );
    }

    // Search for students (optionally by name or section)
    // Search for students (optionally by name or section)
    @GetMapping("/students1")
    public List<Student> searchStudents(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String section) {

        StringBuilder sql = new StringBuilder("SELECT id, name, section FROM student WHERE 1=1");
        java.util.List<Object> params = new java.util.ArrayList<>();

        if (name != null && !name.trim().isEmpty()) {
            sql.append(" AND LOWER(name) LIKE ?");
            params.add("%" + name.toLowerCase() + "%");
        }

        if (section != null && !section.trim().isEmpty()) {
            sql.append(" AND section = ?");
            params.add(section);
        }

        return jdbcTemplate.query(
                sql.toString(),
                params.toArray(),
                (rs, rowNum) -> {
                    Student s = new Student();
                    s.setId(rs.getLong("id"));
                    s.setName(rs.getString("name"));
                    s.setSection(rs.getString("section"));
                    return s;
                }
        );
    }

    // Search for student-book records (optionally by studentId or bookId)
    @GetMapping("/student-books")
    public List<StudentBook> searchStudentBooks(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long bookId) {

        StringBuilder sql = new StringBuilder("SELECT student_id AS studentId, book_id AS bookId, checkin_date AS checkinDate, checkout_date AS checkoutDate FROM STUDENT_BOOK WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (studentId != null) {
            sql.append(" AND student_id = ?");
            params.add(studentId);
        }

        if (bookId != null) {
            sql.append(" AND book_id = ?");
            params.add(bookId);
        }

        sql.append(" ORDER BY checkin_date DESC"); // Order results by most recent check-in first

        // Use the query method with the BeanPropertyRowMapper
        // We use aliases in the SELECT clause to match the camelCase field names in the StudentBook Java class.
        return jdbcTemplate.query(
                sql.toString(),
                params.toArray(),
                new BeanPropertyRowMapper<>(StudentBook.class)
        );
    }


}
