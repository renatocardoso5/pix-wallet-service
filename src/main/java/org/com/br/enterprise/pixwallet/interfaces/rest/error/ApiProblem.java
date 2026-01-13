package org.com.br.enterprise.pixwallet.interfaces.rest.error;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;

public record ApiProblem(String type, String title, int status, String detail, String instance, String path) {
    public static ApiProblem of(HttpStatus status, String title, String detail, HttpServletRequest req) {
        return new ApiProblem("urn:problem-type:" + title, title, status.value(),
                detail, req.getRequestURI(), req.getRequestURI()
        );
    }
}
