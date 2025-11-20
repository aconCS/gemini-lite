package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.Reply;
import gemini_lite.io.exceptions.GeminiSyntaxException;
import gemini_lite.io.replies.TempFailReply;

public class ErrorState implements ClientState {
    @Override
    public void handle(ClientContext ctx) {
        if (ctx.getSocket() != null && !ctx.getSocket().isClosed()) {
            try { ctx.getSocket().close(); } catch (Exception _) {}
        }
        if (ctx.getError() instanceof GeminiSyntaxException) {
            int status = ((GeminiSyntaxException) ctx.getError()).getStatusCode();
            if (status != -1) {
                System.exit(status);
            }
        }
        System.exit(1);
    }

    @Override
    public ClientState next(ClientContext ctx) { return null; }
}
