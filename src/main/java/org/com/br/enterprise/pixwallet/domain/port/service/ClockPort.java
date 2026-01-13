package org.com.br.enterprise.pixwallet.domain.port.service;

import java.time.LocalDateTime;

public interface ClockPort {
    LocalDateTime now();
}
