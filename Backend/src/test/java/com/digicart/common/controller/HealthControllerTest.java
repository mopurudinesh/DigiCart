package com.digicart.common.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.digicart.common.response.HealthResponse;
import org.junit.jupiter.api.Test;

class HealthControllerTest {

    @Test
    void reportsOnlyServiceReadinessWithoutConfigurationDetails() {
        HealthResponse response = new HealthController().health();

        assertEquals(new HealthResponse("UP", "digicart-backend"), response);
    }
}
