package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.exceptions.InvalidGeminiException;
import gemini_lite.io.exceptions.ValidGeminiException;

import java.io.IOException;
import java.net.Socket;
import java.net.URI;

public class ConnectingState implements ClientState{

    private static final int GEMINI_LITE_PORT = 1958;

    @Override
    public void handle(ClientContext ctx) {
        URI uri = ctx.getURI();
        System.err.println("I AM ALIVE" + uri);
        String host = uri.getHost();
        int port = uri.getPort() == -1 ? GEMINI_LITE_PORT : uri.getPort();

        if (host == null){
            System.err.println("Invalid Gemini URL: " + uri + ". Host not found");
            ctx.setError(new ValidGeminiException(59, "Host not found"));
            return;
        }

        try {
            Thread.sleep((ctx.getBackoff()));
            ctx.incrementBackoff();
        } catch (InterruptedException e) {
            System.err.println("Error while waiting for Client's backoff interval");
            System.exit(1);
        }

        try {
            Socket socket = new Socket(host, port);
            socket.setSoTimeout(10000);
            ctx.setSocket(socket);
        } catch (IOException e) {
            System.err.println("Status 50: " + e.getMessage() + "\n I/O Error: " + e.getMessage());
            ctx.setError(e);
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();
        return new SendingRequestState();
    }
}
