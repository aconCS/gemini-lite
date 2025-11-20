package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.exceptions.ValidGeminiException;

public class ErrorState implements ClientState {
    @Override
    public void handle(ClientContext ctx) {
        if (ctx.getSocket() != null && !ctx.getSocket().isClosed()) {
            try { ctx.getSocket().close(); } catch (Exception _) {}
        }
        if (ctx.getError() instanceof ValidGeminiException) {
            int status = ((ValidGeminiException) ctx.getError()).getStatusCode();
            System.exit(status);
        }

        System.exit(1);
    }

    @Override
    public ClientState next(ClientContext ctx) { return null; }
}
