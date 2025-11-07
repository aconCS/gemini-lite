package gemini_lite;

import gemini_lite.io.Reply;
import gemini_lite.io.Request;
import gemini_lite.io.exceptions.GeminiSyntaxException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.rmi.ServerError;

public class Client {
    private static final int GEMINI_LITE_PORT = 1958;

    public static void main(String[] args) {
        if (args.length < 1){
            System.err.println("Usage: java target/bcs2110-2025.jar gemini_lite.Client <URL> [<input>]");
            System.exit(1);
        }

        String urlString = args[0];
        String inputString = args.length > 1 ? args[1] : null;

        try {
            URI uri = new URI(urlString);
            String host = uri.getHost();
            int port = uri.getPort() == -1 ? GEMINI_LITE_PORT : uri.getPort();

            if (host == null){
                System.err.println("Invalid Gemini URL: " + urlString + ". Host not found");
                System.exit(1);
            }

            try (Socket socket = new Socket(host, port)) {
                socket.setSoTimeout(5000);
                OutputStream out = socket.getOutputStream();
                InputStream in = socket.getInputStream();

                Request req = new Request(uri);
                req.format(out);

                /** THIS WILL TRIGGER PROTOCOL EXCEPTION SINCE I
                 * DO NOT ACTUALLY RETURN A REPLY FROM SERVER YET
                 * INPUT STREAM IS EMPTY THEREFORE NO CRLF
                 */
                Reply reply = Reply.parse(in);
                System.out.println(reply);

            } catch (GeminiSyntaxException e) {
                System.err.println("Protocol error: " + e.getMessage());
                System.exit(1);
            } catch (IOException e) {
                System.err.println("Network error: " + e.getMessage());
                System.exit(1);
            }
        } catch (URISyntaxException e) {
            System.err.println("Invalid URL:  " + e.getMessage());

        } catch (Exception e) {
            System.err.println("Unexpected error: " + e);
            System.exit(1);
        }
    }
}
