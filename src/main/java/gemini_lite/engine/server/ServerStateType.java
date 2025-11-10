package gemini_lite.engine.server;

public enum ServerStateType {
    AWAITING_READ,
    PROCESSING_REQUEST,
    READY_TO_WRITE,
    ERROR,
    CLOSED
}