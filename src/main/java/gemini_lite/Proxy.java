package gemini_lite;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.engine.client.ClientEngine;
import gemini_lite.io.Reply;
import gemini_lite.io.Request;
import gemini_lite.io.exceptions.InvalidGeminiException;
import gemini_lite.io.exceptions.ValidGeminiException;
import gemini_lite.io.replies.TempFailReply;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Proxy {

    private static final int DEFAULT_PORT = 9999;
    private static final int MAX_REDIRECTS = 5;

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        try (ServerSocket proxySocket = new ServerSocket(port)) {
            System.out.println("gemini_lite.Proxy listening on port " + port + "...");

            while(true){
                Socket socket = proxySocket.accept();
                new Thread(() -> handleClient(socket)).start();
            }
        } catch (IOException e) {
            // TODO: appropriate proxy error handling according to gemini protocol
            System.err.println("Error while setting up proxy: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void handleClient(Socket socket) {
        try (InputStream in = socket.getInputStream();
             OutputStream out = socket.getOutputStream()){

            try {
                // Receive request from client
                Request req = Request.parse(in);
                System.out.println("Incoming Request -> " + req);

                // Send Request to Server acting as client
                // Replies to Client handled in ProxyRelayState
                ClientContext ctx = new ClientContext(req.getUri());
                ctx.setDownstreamSocket(socket);
                ctx.setProxy(true);
                new ClientEngine(ctx).run();

            } catch (ValidGeminiException e) {
                // TODO: appropriate proxy error handling
                System.err.println("Protocol error from " + socket.getInetAddress() + "-> " + e.getMessage());
                new TempFailReply(e.getStatusCode(), e.getMessage()).format(out);
            } catch (IOException e) {
                // TODO: appropriate proxy error handling
                System.err.println("I/O error from " + socket.getInetAddress() + "-> " + e.getMessage());
                new TempFailReply(40, "Temporary server error").format(out);
            }
        } catch (IOException e) {
            // TODO: appropriate proxy error handling
            System.err.println("Error: Could not connect to client." + e.getMessage());
        }
    }
}
