package org.com.br.enterprise.pixwallet.infrastructure.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class FinancialLogger {

    private static final Logger log = LoggerFactory.getLogger("FINANCIAL");

    private FinancialLogger() {}

    public static void info(String event, Map<String, Object> fields) {
        StringBuilder sb = new StringBuilder(event);
        fields.forEach((k, v) -> sb.append(" ").append(k).append("=").append(v));
        log.info(sb.toString());
    }
}
