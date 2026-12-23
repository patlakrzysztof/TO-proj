package pl.edu.agh.to.clinic.office;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.office.dtos.CreateOfficeRequest;
import pl.edu.agh.to.clinic.office.dtos.OfficeDetailsResponse;
import pl.edu.agh.to.clinic.office.dtos.OfficeResponse;
import pl.edu.agh.to.clinic.shift.ShiftRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class OfficeService {
    private final OfficeRepository officeRepository;
    private final ShiftRepository shiftRepository;

    public OfficeService(OfficeRepository officeRepository, ShiftRepository shiftRepository) {
        this.officeRepository = officeRepository;
        this.shiftRepository = shiftRepository;
    }

    public List<OfficeResponse> getOffices() {
        return officeRepository.findAll().stream().map(OfficeResponse::from).toList();
    }

    public Optional<OfficeResponse> getOfficeByNumber(String number) {
        return officeRepository.findByNumber(number).map(OfficeResponse::from);
    }

    public Optional<OfficeDetailsResponse> getOfficeDetails(int id) {
        return officeRepository.findById(id).map(OfficeDetailsResponse::from);
    }

    @Transactional
    public void deleteOffice(int id) {
        if(!officeRepository.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Office not found");

        if (shiftRepository.existsByOfficeId(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete office with existing shifts");

        officeRepository.deleteById(id);
    }

    @Transactional
    public OfficeResponse createOffice(CreateOfficeRequest req) {
        if(officeRepository.existsByNumber(req.number()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Office with this number already exists");

        Office office = new Office(req.number());
        return OfficeResponse.from(officeRepository.save(office));
    }
}
