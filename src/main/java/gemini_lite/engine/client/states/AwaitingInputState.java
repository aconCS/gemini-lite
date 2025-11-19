package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.Reply;

import java.io.Console;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;


// TODO: Change the whole logic of this because the CLI passed in arg is in the form of {input: String} while here I expect a normal CLI.
public class AwaitingInputState implements ClientState {
    @Override
    public void handle(ClientContext ctx) {
        Reply reply = ctx.getReply();
        String input = ctx.getUserInput();

        if (input == null) {
            Console console = System.console();

            if (console == null) {
                System.err.println("No console available");
                ctx.setError(new IllegalStateException("No console available to receive input."));
                return;
            }

            if (reply.getStatus() == 11){
                input = Arrays.toString(console.readPassword(reply.getMeta()));
            } else {
                input = console.readLine(reply.getMeta());
            }
            ctx.setUserInput(input);
        }

        try {
            // I could have used the input variable, but my brain won't let me
            // I'll call ctx.getUserInput() to make sure it's up to date. (sanity check)
            // TODO: Write unit test that will check this logic
            URI uri = new URI(ctx.getUserInput());
            ctx.setUri(uri);
        } catch (URISyntaxException e ){
            System.err.println("Invalid URL " + e.getMessage());
            System.exit(1);
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();
        return new SendingRequestState();
    }
}
