package com.main_group_ekn47.eventlib.monitoring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Manejador centralizado para el logging de la libreria.
 * Provee metodos para loguear eventos de forma consistente.
 */
@Component
public class LoggingHandler {

    private static final Logger logger = LoggerFactory.getLogger(LoggingHandler.class);

    /**
     * Loguea un mensaje informativo.
     * @param message El mensaje a registrar.
     */
    public void logInfo(String message) {
        logger.info(message);
    }

    /**
     * Loguea un mensaje de error con su excepcion.
     * @param message El mensaje de error.
     * @param error La excepcion que ocurrio.
     */
    public void logError(String message, Throwable error) {
        logger.error(message, error);
    }
}