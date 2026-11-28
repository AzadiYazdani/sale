package com.haraji.baseinfo.service.location.city;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;


@SpringBootTest(classes = CityServiceImpl.class)
@ExtendWith(SpringExtension.class)
class CityServiceImplTest {

    @Autowired
    CityService cityService;

    @Test
    public void getById() {
    }
}
