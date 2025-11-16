// TODO: Find better naming conventions for this

/**
 * Unit tests responsible for testing the validity of the Client's state transitioning logic
 *
 *
 * Expected transitions:
 * <ul>
 *     <li>SENDING_REQUEST, // Next state -> AWAITING_REPLY</li>
 *     <li>AWAITING_REPLY, // Next state -> PROCESSING_REPLY</li>
 *     <li>PROCESSING_REPLY, // Next state -> 1x - AWAITING_INPUT, 2x - DISPLAYING_CONTENT, 3x REDIRECTING</li>
 *     <li>AWAITING_INPUT, // Next state -> SENDING_REQUEST</li>
 *     <li>REDIRECTING, // Next state -> CONNECTING</li>
 *     <li>DISPLAYING_CONTENT,  // Next state -> CLOSED</li>
 *     <li>ERROR, // Next state -> CLOSED</li>
 *     <li>CLOSED // Next state -> heaven if it was a good client, hell if not. (null/none)</li>
 * </ul>
 */
public class ClientStateTransitionTests {

}
