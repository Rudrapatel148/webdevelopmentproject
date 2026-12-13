package ca.college.monitor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:monitor_test")
@AutoConfigureMockMvc
@Transactional
class StockApiTest {
    @Autowired MockMvc mvc;
    String item = """
        {"sku":"ABC","name":"Sample","quantity":2,"reorderLevel":5}
        """;
    @Test void boundaries() {
        assertEquals(1,new Stock("ABC","Test",0,0).suggestedOrder());
        assertEquals(5,new Stock("ABC","Test",5,5).suggestedOrder());
        assertEquals(0,new Stock("ABC","Test",6,5).suggestedOrder());
    }
    @Test void crud() throws Exception {
        String url="/api/stocks";
        mvc.perform(post(url).contentType("application/json").content(item)).andExpect(status().isCreated());
        mvc.perform(post(url).contentType("application/json").content(item)).andExpect(status().isConflict());
        mvc.perform(put(url+"/ABC").contentType("application/json").content(item.replace(":2",":3")))
            .andExpect(jsonPath("$.quantity").value(3));
        mvc.perform(delete(url+"/ABC")).andExpect(status().isNoContent());
        mvc.perform(get(url+"/ABC")).andExpect(status().isNotFound());
    }
    @Test void snapshotAndReport() throws Exception {
        String payload="{\"items\":["+item+"]}";
        mvc.perform(put("/api/snapshot").contentType("application/json").content(payload)).andExpect(status().isNoContent());
        mvc.perform(put("/api/snapshot").contentType("application/json").content(payload.replace(":2",":-1")))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/restock")).andExpect(jsonPath("$.tracked").value(1))
            .andExpect(jsonPath("$.units").value(8)).andExpect(jsonPath("$.alerts[0].sku").value("ABC"));
    }
}
