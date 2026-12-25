package com.codejrny.auth.apiclient;

import com.codejrny.auth.apiclient.age.AgeConsole;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class ApiclientApplicationTests {

    // replaced so the test does not wait for someone to type
    @MockitoBean
    private AgeConsole ageConsole;

    @Test
    void contextLoads() {
    }

}
