package gemini_lite.client_engine.states;

import gemini_lite.client_engine.ClientContext;
import gemini_lite.io.Reply;
import gemini_lite.io.exceptions.ValidGeminiException;
import gemini_lite.io.replies.PermFailReply;

import java.io.IOException;

import static gemini_lite.client_engine.states.ClosedState.closeSockets;

public class ErrorState implements ClientState {
    @Override
    public void handle(ClientContext ctx) {
        if (ctx.isProxy()) {
            try {
                int status = ((ValidGeminiException) ctx.getError()).getStatusCode();
                if (status != 43){
                    ctx.getReply().format(ctx.getDownstreamOut());
                } else {
                    Reply reply = new PermFailReply(43, "Host not found");
                    reply.format(ctx.getDownstreamOut());
                }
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
