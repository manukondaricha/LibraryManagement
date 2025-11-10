package richa.prototype.controller;


import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.web.bind.annotation.*;
import richa.prototype.model.Book;
import richa.prototype.model.Student;
import richa.prototype.model.StudentBook;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Collections;
import java.util.List;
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
                "FOREIGN KEY (student_id) REFERENCES STUDENT(id)," +
                "FOREIGN KEY (book_id) REFERENCES BOOK(id)" +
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
        String sql = "INSERT INTO book (id, name,  bookArrivalDate) VALUES (?, ?, ?)";
        jdbcTemplate.update(
                sql,
                book.getId(),
                book.getName(),
                book.getBookArrivalDate()
        );
        return book;

    }


    // Delete a student by ID
    @DeleteMapping("/student/{studentId}")
    public void deleteStudent(@PathVariable Long studentId) {
        // Implementation: delete student from student table
    }

    // Delete a book by ID
    @DeleteMapping("/book/{bookId}")
    public void deleteBook(@PathVariable Long bookId) {
        // Implementation: delete book from book table
    }

    // Delete a student-book record by studentId and bookId
    @DeleteMapping("/student-book")
    public void deleteStudentBook(@RequestParam Long studentId, @RequestParam Long bookId) {
        // Implementation: delete entry from student-book table
    }

// In src/main/java/richa/prototype/controller/RecordController.java

    @PutMapping("/student-book/{studentId}/{bookId}")
    public StudentBook updateStudentBook(
            @PathVariable Long studentId,
            @PathVariable Long bookId,
            @RequestBody StudentBook studentBook) {
        // Implementation: update the student-book entry for given studentId and bookId
        return null;
    }

    // Search for books (optionally by name)
    @GetMapping("/books")
    public List<Book> searchBooks(@RequestParam(required = false) String name) {
        // Implementation: search books by name or return all
        return Collections.emptyList();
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
        // Implementation: search student-book records by studentId/bookId or return all
        return Collections.emptyList();
    }


}
