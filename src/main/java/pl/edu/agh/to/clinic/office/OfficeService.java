package pl.edu.agh.to.clinic.office;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.office.dtos.CreateOfficeRequest;
import pl.edu.agh.to.clinic.office.dtos.OfficeDetailsResponse;

import java.util.List;
import java.util.Optional;

@Service
public class OfficeService {
    private final OfficeRepository officeRepository;

    public OfficeService(OfficeRepository officeRepository) {
        this.officeRepository = officeRepository;
    }

    public List<Office> getOffices() {
        return officeRepository.findAll();
    }

    public Optional<Office> getOfficesByNumber(String number) {
        return officeRepository.findByNumber(number);
    }

    public Optional<OfficeDetailsResponse> getOfficeDetails(int id) {
        return officeRepository.findById(id).map(OfficeDetailsResponse::from);
    }

    public void deleteOffice(int id) {
        if(!officeRepository.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Office not found");

        officeRepository.deleteById(id);
    }

    @Transactional
    public Office createOffice(CreateOfficeRequest req) {
        if(officeRepository.existsByNumber(req.number()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Office with this number already exists");

        Office office = new Office(req.number());
        return officeRepository.save(office);
    }
}
