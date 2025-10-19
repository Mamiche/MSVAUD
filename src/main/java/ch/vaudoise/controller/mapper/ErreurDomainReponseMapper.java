package ch.vaudoise.controller.mapper;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ch.vaudoise.msvaud.openapi.clientscontrcts.model.ErrorResponse;

public class ErreurDomainReponseMapper {

    public static final ErreurDomainReponseMapper ERREUR_DOMAIN_REPONSE_MAPPER = new ErreurDomainReponseMapper();
    private static final Logger logger = LoggerFactory.getLogger(ErreurDomainReponseMapper.class);

    private ErreurDomainReponseMapper() {

    }

    public ErrorResponse toReponseErreur(String code, String message) {
        var erreurReponse = new ErrorResponse();
        erreurReponse.code(code).message(message);
        logger.error("Erreur Domaine en entrée : code {} et message {}, erreur Controller en sortie {}", code, message, erreurReponse);
        return erreurReponse;
    }
}
