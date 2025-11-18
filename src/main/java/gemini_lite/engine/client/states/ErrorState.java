package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.Reply;
import gemini_lite.io.replies.TempFailReply;

public class ErrorState implements ClientState {
    @Override
    public void handle(ClientContext ctx) {
        if (ctx.getSocket() != null && !ctx.getSocket().isClosed()) {
            try { ctx.getSocket().close(); } catch (Exception _) {}
        }
        if (ctx.getReply() != null) {
            int status = ctx.getReply().getStatus();

            if (status >= 40 && status <= 59) {
                System.exit(status);
            }
        }
        System.exit(1);
    }

    @Override
    public ClientState next(ClientContext ctx) { return null; }
}
