package richa.prototype.model;

import lombok.Data;

import java.time.LocalDate;

@Data
public class Book {
    private Long id;
    private String name;
    private LocalDate bookArrivalDate;

    // Getters and setters
}
