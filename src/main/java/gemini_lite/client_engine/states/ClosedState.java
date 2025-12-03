package gemini_lite.client_engine.states;

import gemini_lite.client_engine.ClientContext;

public class ClosedState implements ClientState {
    @Override
    public void handle(ClientContext ctx) {
        closeSockets(ctx);
        if (ctx.isProxy()) return;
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
