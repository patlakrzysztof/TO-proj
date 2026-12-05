package pl.edu.agh.to.clinic.doctor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import pl.edu.agh.to.clinic.doctor.pwzvalid.PWZ;

@Entity
public class Doctor {
    @Id
    @GeneratedValue
    private int id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(unique=true, nullable = false)
    @PWZ(message = "Invalid PWZ number")
    private String pwz;

    @Column(nullable = false)
    private String specialization;

    public Doctor(String firstName, String lastName, String pwz, String specialization) {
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
    public String getPwz() {
        return pwz;
    }
    public String getSpecialization() {
        return specialization;
    }
}
