package org.com.br.enterprise.pixwallet.infrastructure.time;

import org.com.br.enterprise.pixwallet.domain.port.service.ClockPort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SystemClockAdapter implements ClockPort {

    @Override
    public LocalDateTime now() {
        return LocalDateTime.now();
    }
}