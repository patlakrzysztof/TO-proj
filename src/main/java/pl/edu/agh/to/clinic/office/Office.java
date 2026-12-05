package pl.edu.agh.to.clinic.office;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
@Entity
public class Office {
    @Id
    @GeneratedValue
    private int id;

    @Column(unique=true, nullable = false)
    private String number;

    public Office(String number) {
        this.number = number.trim();
    }

    protected Office() {}

    public int getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }
}
