package gemini_lite;

import gemini_lite.io.Reply;
import gemini_lite.io.Request;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;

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
                System.err.println("Invalid Gemini URL: " + urlString + "host not found");
                System.exit(1);
            }

            try (Socket socket = new Socket(host, port)) {
                socket.setSoTimeout(5000);
                OutputStream out = socket.getOutputStream();
                InputStream in = socket.getInputStream();

                Request req = new Request(uri);

                req.format(out);
            }


        } catch (URISyntaxException | IOException e) {
            throw new RuntimeException(e);
        }
    }
}
