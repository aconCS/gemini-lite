package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.exceptions.ValidGeminiException;

import java.io.IOException;

import static gemini_lite.engine.client.states.ClosedState.closeSockets;

public class ErrorState implements ClientState {
    @Override
    public void handle(ClientContext ctx) {
        if (ctx.isProxy()) {
            try {
                ctx.getReply().format(ctx.getDownstreamOut());
            } catch (IOException e) {
                System.err.println("Error while formatting reply from proxy to client" + e.getMessage());
            }
        }
        closeSockets(ctx);
        if (ctx.getError() instanceof ValidGeminiException) {
            int status = ((ValidGeminiException) ctx.getError()).getStatusCode();
            System.exit(status);
        }
        System.exit(1);
    }

    @Override
    public ClientState next(ClientContext ctx) { return null; }
}
