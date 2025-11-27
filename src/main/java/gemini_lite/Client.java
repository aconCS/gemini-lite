package gemini_lite;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.engine.client.ClientEngine;
import java.net.URI;
import java.net.URISyntaxException;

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

            ClientContext ctx = new ClientContext(uri);
            ctx.setProxy(false);
            ctx.setUserInput(inputString);

            ClientEngine engine = new ClientEngine(ctx);
            engine.run();
        } catch (URISyntaxException e ){
            System.err.println("Invalid URL " + e.getMessage());
            System.exit(1);
        }

    }
}

// 217eda854c535696e8923174578b23d9cac83473
// 217eda854c535696e8923174578b23d9cac83473