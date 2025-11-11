package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;

public class ErrorState implements ClientState {
    @Override
    public void handle(ClientContext ctx) {
        if (ctx.getSocket() != null && !ctx.getSocket().isClosed()) {
            try { ctx.getSocket().close(); } catch (Exception _) {}
        }
        System.exit(1);
    }

    @Override
    public ClientState next(ClientContext ctx) { return null; }
}
