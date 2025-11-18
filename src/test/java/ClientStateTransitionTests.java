import gemini_lite.Client;
import gemini_lite.engine.client.ClientContext;
import gemini_lite.engine.client.states.*;
import gemini_lite.io.replies.InputReply;
import gemini_lite.io.replies.RedirectReply;
import gemini_lite.io.replies.SuccessReply;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests responsible for testing the validity of the Client's state transitioning logic
 *
 *
 * Expected transitions:
 * <ul>
 *     <li>CONNECTING: Next state -> SENDING_REQUEST</li>
 *     <li>SENDING_REQUEST: Next state -> AWAITING_REPLY</li>
 *     <li>AWAITING_REPLY: Next state -> PROCESSING_REPLY</li>
 *     <li>PROCESSING_REPLY: Next state -> 1x - AWAITING_INPUT, 2x - DISPLAYING_CONTENT, 3x REDIRECTING</li>
 *     <li>AWAITING_INPUT: Next state -> SENDING_REQUEST</li>
 *     <li>REDIRECTING: Next state -> CONNECTING</li>
 *     <li>DISPLAYING_CONTENT: Next state -> CLOSED</li>
 *     <li>ERROR: Next state -> null</li>
 *     <li>CLOSED: Next state -> heaven if it was a good client, hell if not. (null)</li>
 * </ul>
 */
public class ClientStateTransitionTests {

    // TODO: Ask if I should do the state.handle() in unit tests
    @Test
    public void ConnectingRequestTransition() throws Exception {
        ClientState state = new ConnectingState();
        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/"));

        assertEquals(SendingRequestState.class, state.next(ctx).getClass());
    }

    @Test
    public void SendingRequestTransition() throws Exception{
        ClientState state = new SendingRequestState();
        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/"));

        assertEquals(AwaitingReplyState.class, state.next(ctx).getClass());
    }

    @Test
    public void AwaitingReplyTransition() throws Exception{
        ClientState state = new AwaitingReplyState();
        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/"));

        assertEquals(ProcessingReplyState.class, state.next(ctx).getClass());
    }

    @Test void ProcessingReplyTransition() throws Exception{
        ClientState state = new ProcessingReplyState();
        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/"));


        // Case 1: Input Reply
        ctx.setReply(new InputReply(10, "Query: "));
        state.handle(ctx);
        assertEquals(AwaitingInputState.class, state.next(ctx).getClass());

        // Case 2: Redirect Reply
        ctx.setReply(new RedirectReply(30, "gemini-lite://localhost/redirect.txt"));
        state.handle(ctx);
        assertEquals(RedirectingState.class, state.next(ctx).getClass());

        // Case 3: Success Reply
        ctx.setReply(new SuccessReply(20, "text/gemini", "body".getBytes()));
        state.handle(ctx);
        assertEquals(DisplayingContentState.class, state.next(ctx).getClass());
    }

    @Test
    public void AwaitingInputTransition() throws Exception{
        ClientState state = new AwaitingInputState();
        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/"));

        assertEquals(SendingRequestState.class, state.next(ctx).getClass());
    }

    @Test
    public void DisplayingContentTransition() throws Exception{
        ClientState state = new DisplayingContentState();
        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/"));

        ctx.setReply(new SuccessReply(20, "text/gemini", "body".getBytes()));
        state.handle(ctx);
        assertEquals(ClosedState.class, state.next(ctx).getClass());
    }

    @Test
    public void RedirectingTransition() throws Exception{
        ClientState state = new RedirectingState();
        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/"));

        assertEquals(ConnectingState.class, state.next(ctx).getClass());
    }

    @Test void ErrorTransition() throws Exception{
        ClientState state = new ErrorState();
        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/"));

        ctx.setError(new Exception("ignored"));
        assertNull(state.next(ctx));
    }


    @Test
    public void ClosedTransition() throws Exception{
        ClientState state = new ClosedState();
        ClientContext ctx = new ClientContext(new URI("gemini-lite://localhost/"));

        assertNull(state.next(ctx));
    }



}
