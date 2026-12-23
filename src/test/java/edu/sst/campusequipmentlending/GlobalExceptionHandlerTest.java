package edu.sst.campusequipmentlending;

import edu.sst.campusequipmentlending.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {
    @RestController
    static class FailingController {
        @GetMapping("/simulated-failure")
        public String fail() { throw new IllegalStateException("sensitive diagnostic"); }
    }

    @Test
    void unexpectedFailureDoesNotExposeDiagnostics() throws Exception {
        MockMvcBuilders.standaloneSetup(new FailingController())
                .setControllerAdvice(new GlobalExceptionHandler()).build()
                .perform(get("/simulated-failure"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("""
                    {"status":500,"message":"Internal server error","path":"/simulated-failure","errors":{}}
                    """, true));
    }
}
