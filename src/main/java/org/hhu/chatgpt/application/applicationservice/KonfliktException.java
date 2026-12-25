package org.hhu.chatgpt.application.applicationservice;

/** Die Daten wurden seit dem Laden von jemand anderem geändert. */
public class KonfliktException extends RuntimeException {

    public KonfliktException(String message) {
        super(message);
    }

    public KonfliktException(String message, Throwable cause) {
        super(message, cause);
    }
}
