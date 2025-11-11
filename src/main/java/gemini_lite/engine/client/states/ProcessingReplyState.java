package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.Reply;
import gemini_lite.io.exceptions.GeminiSyntaxException;

public class ProcessingReplyState implements ClientState {

    @Override
    public void handle(ClientContext ctx) {
        Reply reply = ctx.getReply();

        if (reply == null) {
            ctx.setError(new IllegalStateException("Illegal State Error: Received null reply"));
            return;
        }

        int status = reply.getStatus();

        if (status < 10 || status > 59){
            ctx.setError(new GeminiSyntaxException(50, "Unhandled Gemini status code: " + status));
            return;
        }

        // Errors are in range 40-59 and anything above 59 gets filtered above.
        /* From Project documentation -> If, however, any other reply status code is received (i.e. codes starting with 4 or 5),
        *  print a descriptive error message to System.err, and terminate with process exit code the same as the reply status code.
        */
        String meta = reply.getMeta();
        if (status >= 40) {
            System.err.println("Status: " + status + "\n Error: " + meta);
            ctx.setError(new GeminiSyntaxException(status, meta));
            return;
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();

        int status = ctx.getReply().getStatus();

        if (status >= 10 && status <= 19) {
            return new AwaitingInputState();
        } else if (status >= 20 && status <= 29) {
            return new DisplayingContentState();
        } else if (status >= 30 && status <= 39) {
            return new RedirectingState();
        } else {
            GeminiSyntaxException gse = new GeminiSyntaxException(status, "Unhandled Gemini status code: " + status);
            // TODO: Look into how exception.toString() works to decide the most optimal way to print gse.
            System.err.println(gse.getStatusCode() + " " + gse.getMessage());
            ctx.setError(gse);
            return new ErrorState();
        }
    }
}
