package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.Reply;
import gemini_lite.io.replies.SuccessReply;

import java.io.IOException;

public class DisplayingContentState implements ClientState {
    /*
    If, after handling inputs, redirects and “slow down” responses,
    the final result has reply status code in the “success” range,
    your program should simply dump the raw bytes of the response to System.out and terminate with process exit code 0.
     */
    @Override
    public void handle(ClientContext ctx) {
        Reply reply = ctx.getReply();
        byte[] body = ((SuccessReply) reply).getBody();

        if (ctx.isProxy()) {
            try {
                ctx.getReply().format(ctx.getDownstreamOut());
            } catch (IOException e) {
                System.err.println("Error while formatting reply from proxy to client" + e.getMessage());
            }
        }

        try {
            System.out.write(body);
            System.out.flush();
        } catch (IOException e) {
            System.err.println("IO Error: " + e.getMessage());
            ctx.setError(e);
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();
        if (ctx.isProxy()) return new ProxyRelayState();
        return new ClosedState();
    }
}
