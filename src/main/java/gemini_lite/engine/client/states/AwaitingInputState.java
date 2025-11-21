package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.Reply;
import gemini_lite.io.replies.InputReply;

import java.io.Console;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;


public class AwaitingInputState implements ClientState {

    @Override
    public void handle(ClientContext ctx) {
        if (ctx.isProxy()) {
            return;
        }

        Reply reply = ctx.getReply();
        String input = ctx.getUserInput();

        if (input != null) {
            try {
                URI oldURI = ctx.getURI();

                URI newURI = new URI (
                        oldURI.getScheme(),
                        oldURI.getAuthority(),
                        oldURI.getPath(),
                        input,
                        null
                );

                ctx.setUri(newURI);
                return;
            } catch (URISyntaxException e){
                System.err.println("Error while parsing new URI from input " + e.getMessage());
                System.exit(1);
            }
        }

        Console console = System.console();

        if (console == null ) {
            try {
                System.err.println("No console available, using Scanner(System.in) as headless fallback");
                Scanner scanner = new Scanner(System.in);
                input = scanner.nextLine();
            } catch (NoSuchElementException e){
                System.err.println("No input passed in scanner, continuing...");
            }

        } else {
            input = (reply.getStatus() == 11)
                    ? Arrays.toString(console.readPassword(reply.getMeta()))
                    : console.readLine(reply.getMeta());
        }

        try {
            if (input != null) {
                ctx.setUri(new URI(input));
            } else {
                IllegalStateException exception = new IllegalStateException("Error settings new URI, input is null");
                System.err.println(exception.getMessage());
                ctx.setError(exception);
            }

        } catch (URISyntaxException e) {
            System.err.println("Error while parsing input URI from console: " + e.getMessage());
            ctx.setError(e);
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();
        if (ctx.isProxy()) return new ProxyRelayState();
        return new ConnectingState();
    }
}
