package gemini_lite.engine.client;

public enum ClientStateType {
    SENDING_REQUEST, // Next state -> AWAITING_REPLY
    AWAITING_REPLY, // Next state -> PROCESSING_REPLY
    PROCESSING_REPLY, // Next state -> 1x - AWAITING_INPUT, 2x - DISPLAYING_CONTENT, 3x REDIRECTING
    AWAITING_INPUT, // Next state -> SENDING_REQUEST
    REDIRECTING, // Next state -> CONNECTING
    DISPLAYING_CONTENT,  // Next state -> CLOSED
    ERROR, // Next state -> CLOSED
    CLOSED // Next state -> heaven if it was a good client, hell if not.
}
