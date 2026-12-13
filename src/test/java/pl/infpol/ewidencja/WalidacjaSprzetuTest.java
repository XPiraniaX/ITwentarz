package pl.infpol.ewidencja;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Wymagane pola nie mogą być puste, numery muszą być unikalne, strony wymagają logowania. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WalidacjaSprzetuTest {

    @Autowired MockMvc mvc;

    @Test
    void bezLogowaniaPrzekierowujeNaStroneLogowania() throws Exception {
        mvc.perform(get("/sprzet")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/logowanie"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void pusteWymaganePolaPokazujaBledy() throws Exception {
        mvc.perform(post("/sprzet/zapisz").with(csrf()).param("nazwa", "").param("numerInwentarzowy", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("sprzet/formularz"))
                .andExpect(model().attributeHasFieldErrors("sprzet",
                        "nazwa", "kategoria", "numerInwentarzowy", "numerSeryjny", "dataZakupu", "koniecGwarancji"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void powtorzonyNumerInwentarzowyJestOdrzucany() throws Exception {
        mvc.perform(post("/sprzet/zapisz").with(csrf())
                        .param("nazwa", "Test").param("kategoria", "LAPTOP")
                        .param("numerInwentarzowy", "INW-2025-001").param("numerSeryjny", "UNIKALNY-123")
                        .param("dataZakupu", "2026-01-01").param("koniecGwarancji", "2029-01-01"))
                .andExpect(view().name("sprzet/formularz"))
                .andExpect(model().attributeHasFieldErrorCode("sprzet", "numerInwentarzowy", "unikalny"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void protokolPdfJestGenerowany() throws Exception {
        mvc.perform(get("/przekazania/1/protokol.pdf"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"));
    }
}
