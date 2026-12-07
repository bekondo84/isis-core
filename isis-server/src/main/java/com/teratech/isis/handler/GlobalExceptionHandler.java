package com.teratech.isis.handler;


import com.teratech.exceptions.ApplicationException;
import io.jsonwebtoken.ExpiredJwtException;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.lang.reflect.InvocationTargetException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    @ExceptionHandler(InvocationTargetException.class)
    public ResponseEntity<ErrorResponse> handleInvocationTargetException(InvocationTargetException e, WebRequest request) {
         Throwable cause = e.getCause();
         if (cause instanceof ApplicationException) {
             return handleApplicationException((ApplicationException) cause, request);
         }  else {
             return  handleException((Exception) cause, request);
         }
    }

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponse> handleApplicationException(ApplicationException e, WebRequest request) {
        //LOG.info("Inside ApplicationException handler  ::: "+e.getMessage());
        ErrorResponse error = new ErrorResponse().setDate(LocalDateTime.now())
                .setMessage(e.getMessage())
                .setStatus(getHttpStatus(e).value())
                .setErroCode(ApplicationException.class.getName())
                .setTitle(StringUtils.isBlank(e.getTitle()) ?  "System error": e.getTitle());

        LOG.error(e.getMessage(), e);
        return new ResponseEntity<>(error, getHttpStatus(e));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e, WebRequest request) {
       // LOG.info("Inside Exception handler");
        Throwable cause = ExceptionUtils.getRootCause(e);
        if (cause instanceof ApplicationException) {
            return handleApplicationException((ApplicationException) cause, request);
        }
        ErrorResponse error = new ErrorResponse().setDate(LocalDateTime.now())
                .setMessage(Objects.nonNull(cause) ? cause.getMessage() : e.getMessage())
                .setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .setErroCode(Exception.class.getName())
                .setTitle("System Error");

        LOG.error(e.getMessage(), e);
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private static HttpStatus getHttpStatus(ApplicationException e) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        if (e.getCode().equals("404")) {
            status = HttpStatus.NOT_FOUND;
        } else if (e.getCode().equals("204")) {
            status = HttpStatus.NO_CONTENT;
        }
        return status;
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Object> handleExpiredJwtException(ExpiredJwtException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.UNAUTHORIZED.value());
        body.put("error", "Unauthorized");
        body.put("message", "Le jeton de connexion (JWT) a expiré. Veuillez vous reconnecter.");
        body.put("path", "Erreur d'authentification");
        LOG.error(ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }
}
