package gemini_lite.client_engine.states;

import gemini_lite.client_engine.ClientContext;
import gemini_lite.io.Request;

import java.io.IOException;

public class ProxyRelayState implements ClientState {
    @Override
    public void handle(ClientContext ctx) {
        // Send reply to client
        try {
            ctx.getReply().format(ctx.getDownstreamOut());
        } catch (IOException e) {
            System.err.println("Network error: " + e.getMessage());
            ctx.setError(e);
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();

        if (ctx.getReply().getStatus() / 10 == 1) {
            return new AwaitingReplyState();
        }
        return new ClosedState();
    }
}
