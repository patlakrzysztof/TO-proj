package pl.edu.agh.to.clinic.office;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.edu.agh.to.clinic.office.dtos.CreateOfficeRequest;
import pl.edu.agh.to.clinic.office.dtos.OfficeDetailsResponse;
import pl.edu.agh.to.clinic.office.dtos.OfficeResponse;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OfficeController.class)
class OfficeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OfficeService officeService;

    @Test
    void shouldReturnAllOfficesWhenNumberIsNotProvided() throws Exception {
        OfficeResponse officeResponse = new OfficeResponse(1, "0-1");
        when(officeService.getOffices()).thenReturn(List.of(officeResponse));

        mockMvc.perform(get("/offices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].number").value("0-1"));

        // trzeba sie upewnic ze kontroler wszed do galezi else (bez filtrowania po numerze)
        verify(officeService).getOffices();
        verify(officeService, never()).getOfficesByNumber(any());
    }

    @Test
    void shouldReturnFilteredOfficeWhenNumberIsProvided() throws Exception {
        OfficeResponse officeResponse = new OfficeResponse(1, "0-1");
        when(officeService.getOfficesByNumber("0-1")).thenReturn(Optional.of(officeResponse));

        mockMvc.perform(get("/offices").param("number", "0-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].number").value("0-1"));

        // Kontroler powinien zamienić Optional na listę jednoelementową i nie pobierać wszystkich gabinetów
        verify(officeService).getOfficesByNumber("0-1");
        verify(officeService, never()).getOffices();
    }

    @Test
    void shouldReturnEmptyListWhenOfficeWithGivenNumberDoesNotExist() throws Exception {
        when(officeService.getOfficesByNumber("9-9")).thenReturn(Optional.empty());

        // brak pasującego gabinetu zwraca 200 OK z pustą listą [] zamiast 404
        mockMvc.perform(get("/offices").param("number", "9-9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    @Test
    void shouldReturn200WhenOfficeDetailsAreFound() throws Exception {
        OfficeDetailsResponse details = new OfficeDetailsResponse(1, "0-1", List.of());
        when(officeService.getOfficeDetails(1)).thenReturn(Optional.of(details));

        mockMvc.perform(get("/offices/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.number").value("0-1"));
    }

    @Test
    void shouldReturn404WhenOfficeDetailsNotFound() throws Exception {
        when(officeService.getOfficeDetails(99)).thenReturn(Optional.empty());

        // Kontroler rzuca ResponseStatusException(HttpStatus.NOT_FOUND) dla pustego Optionala
        mockMvc.perform(get("/offices/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateOfficeAndReturn201WhenRequestIsValid() throws Exception {
        OfficeResponse officeResponse = new OfficeResponse(1, "0-1");
        when(officeService.createOffice(any(CreateOfficeRequest.class))).thenReturn(officeResponse);

        String validJson = """
                {
                    "number": "0-1"
                }
                """;

        mockMvc.perform(post("/offices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.number").value("0-1"));
    }

    @Test
    void shouldReturn400WhenRequestPayloadIsInvalid() throws Exception {
        String invalidJson = """
                {
                    "number": ""
                }
                """;

        // @Valid odrzuca puste/niepoprawne pole przed wywołaniem serwisu
        mockMvc.perform(post("/offices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(officeService, never()).createOffice(any());
    }

    @Test
    void shouldDeleteOfficeAndReturn204() throws Exception {
        mockMvc.perform(delete("/offices/1"))
                .andExpect(status().isNoContent());

        verify(officeService).deleteOffice(1);
    }
}
