package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;

import java.io.IOException;

public class ClosedState implements ClientState {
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
        System.exit(0);
    }

    static void closeSockets(ClientContext ctx) {
        if (ctx.getDownstreamSocket() != null && !ctx.getDownstreamSocket().isClosed()) {
            try { ctx.getDownstreamSocket().close(); } catch (Exception _) {}
        }
        if (ctx.getUpstreamSocket() != null && !ctx.getUpstreamSocket().isClosed()) {
            try { ctx.getUpstreamSocket().close(); } catch (Exception _) {}
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        return null;
    }
}
