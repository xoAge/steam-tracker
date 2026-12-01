package io.github.xoage.steamtracker.api;

import io.github.xoage.steamtracker.domain.AppNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**Единый формат ошибок (ProblemDetail). Ошибки Spring MVC.*/
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(AppNotFoundException.class)
    ProblemDetail handleNotFound(AppNotFoundException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setTitle("Игра не найдена");
        return problem;
    }
}
