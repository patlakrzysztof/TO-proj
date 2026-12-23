package pl.edu.agh.to.clinic.doctor;

import jakarta.persistence.*;
import pl.edu.agh.to.clinic.doctor.pwzvalid.PWZ;
import pl.edu.agh.to.clinic.shift.Shift;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Doctor {
    @Id
    @GeneratedValue
    private int id;

    @OneToMany(mappedBy = "doctor")
    private List<Shift> shifts = new ArrayList<>();

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(unique=true, nullable = false)
    @PWZ
    private String pwz;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Specialization specialization;

    public Doctor(String firstName, String lastName, String pwz, Specialization specialization) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.pwz = pwz;
        this.specialization = specialization;
    }

    public Doctor() {}

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public String getPwz() {return pwz;}
    public Specialization getSpecialization() {return specialization;}
    public List<Shift> getShifts() {return shifts;}
}
