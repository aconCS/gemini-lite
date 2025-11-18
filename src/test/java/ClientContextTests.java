import gemini_lite.engine.client.ClientContext;
import gemini_lite.engine.client.states.ClientState;
import gemini_lite.engine.client.states.ConnectingState;
import gemini_lite.engine.client.states.SendingRequestState;
import gemini_lite.io.replies.InputReply;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests regarding the correct initialization and assignment of variables inside the context class
 * While handling Client States variables inside context are being modified, these unit tests are written to ensure
 * that they behave as expected
 */
class ClientContextTests {

}
