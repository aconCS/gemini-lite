package gemini_lite.client_engine.states;

import gemini_lite.client_engine.ClientContext;
import gemini_lite.io.Reply;
import gemini_lite.io.exceptions.ProxyException;
import gemini_lite.io.exceptions.ValidGeminiException;
import gemini_lite.io.replies.TempFailReply;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import static gemini_lite.client_engine.states.ClosedState.closeSockets;

public class ErrorState implements ClientState {
    @Override
    public void handle(ClientContext ctx){
        if (ctx.isProxy()) {
            try {
                if (!(ctx.getError() instanceof ValidGeminiException)){
                    Reply reply = new TempFailReply(43, ctx.getError().getMessage());
                    reply.format(ctx.getDownstreamOut());
                } else if (ctx.getReply() != null) {
                    ctx.getReply().format(ctx.getDownstreamOut());
                }
            } catch (IOException e) {
                System.err.println("Error while formatting reply from proxy to client" + e.getMessage());
            }
            return;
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
// 1. Request of format: gemini-lite://localhost/cat.txt
// 2. input = penis
// Lets make method that modifies Request to this:
// gemini-lite://localhost/cat.txt?penis