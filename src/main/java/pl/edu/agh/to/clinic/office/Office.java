package pl.edu.agh.to.clinic.office;

import jakarta.persistence.*;
import pl.edu.agh.to.clinic.shift.Shift;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Office {
    @Id
    @GeneratedValue
    private int id;

    @OneToMany(mappedBy = "office")
    private List<Shift> shifts = new ArrayList<>();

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
    public List<Shift> getShifts() {return shifts;}
}
