package gemini_lite.engine.server;

public enum ServerState {
    AWAITING_REQUEST, // -> Pr
    PROCESSING_REQUEST,
    READY_TO_WRITE,
    ERROR,
    CLOSED
}