package gemini_lite;

import gemini_lite.client_engine.ClientContext;
import gemini_lite.client_engine.ClientEngine;
import gemini_lite.io.exceptions.InvalidGeminiException;
import gemini_lite.util.ReplyUtils;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.rmi.ServerError;

public class Client {

    public static void main(String[] args) {
        if (args.length < 1){
            System.err.println("Usage: java target/bcs2110-2025.jar gemini_lite.Client <URL> [<input>]");
            System.exit(1);
        }

        String urlString = args[0];
        String inputString = args.length > 1 ? args[1] : null;

        try {
            URI uri = new URI(urlString);

            ReplyUtils.validateURI(uri);

            ClientContext ctx = new ClientContext(uri);
            ctx.setUserInput(inputString);
            ctx.setProxy(false);

            ClientEngine engine = new ClientEngine(ctx);
            engine.run();
        } catch (URISyntaxException e ){
            System.err.println("Invalid URL " + e.getMessage());
            System.exit(1);
        } catch (InvalidGeminiException e) {
            System.err.println("Invalid Syntax Exception: " + e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("I/O Exception while parsing URI." + e.getMessage());
            System.exit(1);
        }

    }
}
