package gemini_lite;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.engine.client.ClientEngine;
import gemini_lite.io.Reply;
import gemini_lite.io.Request;
import gemini_lite.io.exceptions.GeminiSyntaxException;
import gemini_lite.io.replies.TempFailReply;
import gemini_lite.util.FileSystemRequestHandler;
import gemini_lite.util.RequestHandler;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Proxy {

    private static final int DEFAULT_PORT = 9999;
    private static final int MAX_REDIRECTS = 5;

    /*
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
                // TODO: ask if Proxy must do error checking
                // TODO: this will currently not work with inputs (i think) so i will fix it.
                // Current assumption is that the only time proxy will need to talk to client is on final reply or required input
                // Could probably be fixed with a slightly modified ClientEngine called ProxyEngine or smth.
                ClientContext ctx = new ClientContext(req.getUri());
                new ClientEngine(ctx).run();

                // Receive Reply from server
                Reply reply = ctx.getReply();

                // Send reply to client acting as server
                reply.format(out);
            } catch (GeminiSyntaxException e) {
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
    } */
}
