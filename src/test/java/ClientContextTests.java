import gemini_lite.engine.client.ClientContext;
import gemini_lite.engine.client.states.AwaitingInputState;
import gemini_lite.engine.client.states.ClientState;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests regarding the correct initialization and assignment of variables inside the context class
 * While handling Client States variables inside context are being modified, these unit tests are written to ensure
 * that they behave as expected
 */
class ClientContextTests {

    @Test
    // Spaces must be encoded as %20
    public void InputSpaceEncoding() throws URISyntaxException {
        String input = "cat says meow";

        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/"));
        ctx.setUserInput(input);

        assertEquals("cat%20says%20meow", ctx.getUserInput());
    }

    @Test
    // Input passed in from arg[1]
    public void ArgInput() throws URISyntaxException {
        String input = "cat says meow";

        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/cat.txt"));
        ctx.setUserInput(input);

        // Simulate Client interaction
        AwaitingInputState inputState = new AwaitingInputState();
        inputState.handle(ctx);

        assertEquals("gemini-lite://localhost/cat.txt?cat%20says%20meow", ctx.getURI().toString());
    }

    @Test
    // Input passed in from Console
    public void ConsoleInput() throws URISyntaxException {
        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/cat.txt"));

        // Simulate Client interaction
        String simulatedInput = "gemini-lite://localhost/cat.txt?cat%20says%20meow";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        AwaitingInputState inputState = new AwaitingInputState();
        inputState.handle(ctx);

        assertEquals("gemini-lite://localhost/cat.txt?cat%20says%20meow", ctx.getURI().toString());
    }
}
