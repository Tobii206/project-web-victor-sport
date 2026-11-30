package com.example.victorsport;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.jpa.database-platform=org.hibernate.dialect.SQLServerDialect")
class DatnWebVictorSportApplicationTests {

    @Test
    void contextLoads() {
    }

}
