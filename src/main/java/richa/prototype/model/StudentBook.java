package richa.prototype.model;

import lombok.Data;

import java.time.LocalDate;

@Data
public class StudentBook {
    private Long studentId;
    private Long bookId;
    private LocalDate checkinDate;
    private LocalDate checkoutDate;

    // Getters and setters
}
