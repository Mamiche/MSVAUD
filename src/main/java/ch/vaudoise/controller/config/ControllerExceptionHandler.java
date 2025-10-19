package ch.vaudoise.controller.config;

import ch.vaudoise.domain.client.exception.ClientException;
import ch.vaudoise.domain.contract.exception.ContractException;
import ch.vaudoise.msvaud.openapi.clientscontrcts.model.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;

import static ch.vaudoise.controller.mapper.ErreurDomainReponseMapper.ERREUR_DOMAIN_REPONSE_MAPPER;

@ControllerAdvice
public class ControllerExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger commonLogger = LoggerFactory.getLogger(ControllerExceptionHandler.class);

    private static final String GUILLEMET = "\"";
    private static final String ECHAPPEMENT_GUILLEMET = "\\\"";


    public ControllerExceptionHandler() {
        super();
    }

    @ExceptionHandler(ClientException.class)
    public ResponseEntity<ErrorResponse> clientException(ClientException ex) {
        commonLogger.error("clientException : ", ex);
        return initialisationErreurFonctionnelle(ex.getErreurDomaine().code(), ex.getErreurDomaine().message(), ex);
    }

    @ExceptionHandler(ContractException.class)
    public ResponseEntity<ErrorResponse> contractException(ContractException ex) {
        commonLogger.error("contractException : ", ex);
        return initialisationErreurFonctionnelle(ex.getErreurDomaine().code(), ex.getErreurDomaine().message(), ex);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ErrorResponse> exceptionInconnue(HttpServletRequest request, Exception exception) {
        return initialisationErreurTechnique(request, exception);
    }

    private ResponseEntity<ErrorResponse> initialisationErreurFonctionnelle(String code, String message, RuntimeException exception) {
        commonLogger.error("Exception Métier : ", exception);
        var errorResponse = ERREUR_DOMAIN_REPONSE_MAPPER.toReponseErreur(code, message);
        return ResponseEntity.badRequest().body(errorResponse);
    }

    private ResponseEntity<ErrorResponse> initialisationErreurTechnique(HttpServletRequest request, Exception exception) {
        var errorResponse = new ErrorResponse();
        errorResponse.setCode("V500");
        String cause = exception.getCause() != null ? exception.getCause().getMessage() : exception.getMessage();
        errorResponse.setMessage(getMessageBasique(request.getRequestURI()) + " : " + formatterMessageTechnique(cause));
        commonLogger.error("Exception Technique :", exception);
        return ResponseEntity.internalServerError().body(errorResponse);
    }

    private String getMessageBasique(String uri) {
        LocalDateTime now = LocalDateTime.now();
        return "Erreur interne du service msvaud à " + now.getHour() + ":" + now.getMinute() + " sur " + uri;
    }

    private String formatterMessageTechnique(String cause) {
        return StringUtils.replaceEach(cause, new String[]{GUILLEMET}, new String[]{ECHAPPEMENT_GUILLEMET});
    }
}