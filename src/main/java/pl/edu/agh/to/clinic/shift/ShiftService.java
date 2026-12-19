package pl.edu.agh.to.clinic.shift;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.doctor.Doctor;
import pl.edu.agh.to.clinic.doctor.DoctorRepository;
import pl.edu.agh.to.clinic.office.Office;
import pl.edu.agh.to.clinic.office.OfficeRepository;
import pl.edu.agh.to.clinic.shift.dtos.CreateShiftRequest;
import pl.edu.agh.to.clinic.shift.dtos.ShiftDetailsResponse;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ShiftService {
    private final ShiftRepository shiftRepository;
    private final DoctorRepository doctorRepository;
    private final OfficeRepository officeRepository;


    public ShiftService(ShiftRepository shiftRepository,
                        DoctorRepository doctorRepository,
                        OfficeRepository officeRepository) {
        this.shiftRepository = shiftRepository;
        this.doctorRepository = doctorRepository;
        this.officeRepository = officeRepository;
    }

    public List<ShiftDetailsResponse> getShifts() {
        return shiftRepository
                .findAll()
                .stream()
                .map(ShiftDetailsResponse::from)
                .toList();
    }

    public Optional<ShiftDetailsResponse> getShiftDetails(int id) {
        return shiftRepository.findById(id).map(ShiftDetailsResponse::from);
    }

    private boolean hasOverlap(List<Shift> existingShifts, CreateShiftRequest req) {
        return existingShifts.stream().anyMatch(shift -> shift.getStartTime().isBefore(req.endTime())
                && req.startTime().isBefore(shift.getEndTime()));
    }

    @Transactional
    public ShiftDetailsResponse createShift(CreateShiftRequest req){
        if(!req.startTime().isBefore(req.endTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift start time must be before end time");
        }

        Doctor doctor = doctorRepository.findById(req.doctorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
        Office office = officeRepository.findById(req.officeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Office not found"));

        if (hasOverlap(shiftRepository.findAllByDoctorIdAndDate(req.doctorId(), req.date()), req)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Doctor already has a shift at this time");
        }
        if (hasOverlap(shiftRepository.findAllByOfficeIdAndDate(req.officeId(), req.date()), req)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "There is a shift in this office at this time");
        }

        Shift shift = new Shift(doctor, office, req.date(), req.startTime(), req.endTime());

        return ShiftDetailsResponse.from(shiftRepository.save(shift));
    }

    @Transactional
    public void deleteShift(int id){
        if(!shiftRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift not found");
        }
        shiftRepository.deleteById(id);
    }

}
