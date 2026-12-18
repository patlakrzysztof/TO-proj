package pl.edu.agh.to.clinic.shift;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.doctor.DoctorRepository;
import pl.edu.agh.to.clinic.office.OfficeRepository;
import pl.edu.agh.to.clinic.shift.dtos.CreateShiftRequest;
import pl.edu.agh.to.clinic.shift.dtos.ShiftDetailsResponse;

import java.time.LocalTime;
import java.util.Optional;

@Service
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

    public Optional<ShiftDetailsResponse> getShiftDetailed(int id) {
        return shiftRepository.findById(id).map(ShiftDetailsResponse::from);
    }

    public void createShift(CreateShiftRequest req){
        if(doctorRepository.existsById(req.doctorId()))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");
        if(officeRepository.existsById(req.officeId()))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Office not found");

        if(req.startTime().isAfter(req.endTime())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift start time must be before end time");
        }

    }

    public void deleteShift(int id){
    }

}
