package pl.edu.agh.to.clinic.shift;

import jakarta.persistence.*;
import pl.edu.agh.to.clinic.doctor.Doctor;
import pl.edu.agh.to.clinic.office.Office;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class Shift {
    @Id
    @GeneratedValue
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @ManyToOne(optional = false)
    @JoinColumn(name = "office_id", nullable = false)
    private Office office;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    public Shift(Doctor doctor, Office office, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.doctor = doctor;
        this.office = office;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    protected Shift(){}

    public int getId() {return id;}

    public Doctor getDoctor() { return doctor; }
    public Office getOffice() {return office;}
    public LocalDate getDate() {return date;}
    public LocalTime getStartTime() {return startTime;}
    public LocalTime getEndTime() {return endTime;}
}