package pl.edu.agh.to.clinic.doctor;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.doctor.dtos.CreateDoctorRequest;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorDetailsResponse;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorResponse;

import java.util.List;
import java.util.Optional;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<DoctorResponse> getDoctors() {
        return doctorRepository.findAll().stream().map(DoctorResponse::from).toList();
    }

    public Optional<DoctorResponse> getDoctorByPwz(String pwz) {
        return doctorRepository.findByPwz(pwz).map(DoctorResponse::from);
    }

    public Optional<DoctorDetailsResponse> getDoctorDetails(int id) {
        return doctorRepository.findById(id).map(DoctorDetailsResponse::from);
    }

    public void deleteDoctor(int id) {
        if(!doctorRepository.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");

        doctorRepository.deleteById(id);
    }

    @Transactional
    public DoctorResponse createDoctor(CreateDoctorRequest req) {
        if(doctorRepository.existsByPwz(req.pwz()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Doctor with this PWZ already exists");

        Doctor doctor = new Doctor(req.firstName(), req.lastName(), req.pwz(), req.specialization());
        return DoctorResponse.from(doctorRepository.save(doctor));
    }
}

