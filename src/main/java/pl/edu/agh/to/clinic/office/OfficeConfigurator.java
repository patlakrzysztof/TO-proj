package pl.edu.agh.to.clinic.office;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OfficeConfigurator {
    private final OfficeRepository officeRepository;

    public OfficeConfigurator(OfficeRepository officeRepository) {
        this.officeRepository = officeRepository;
    }

    @PostConstruct
    private void initOffices() {
        if(officeRepository.count() == 0) {
            Office office1 = new Office("0-1");
            Office office2 = new Office("0-2");

            officeRepository.save(office1);
            officeRepository.save(office2);
        }
    }
}
