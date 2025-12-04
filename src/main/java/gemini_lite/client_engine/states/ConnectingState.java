package gemini_lite.client_engine.states;

import gemini_lite.client_engine.ClientContext;
import gemini_lite.io.exceptions.InvalidGeminiException;
import gemini_lite.io.exceptions.ProxyException;
import gemini_lite.io.exceptions.ValidGeminiException;
import gemini_lite.util.ReplyUtils;

import java.io.IOException;
import java.net.Socket;
import java.net.URI;

public class ConnectingState implements ClientState{

    private static final int GEMINI_LITE_PORT = 1958;

    @Override
    public void handle(ClientContext ctx) {
        try {
            ReplyUtils.validateURI(ctx.getURI());
        } catch (IOException e) {
            System.err.println("Attempted to send invalid URI " + e.getMessage());

            if(ctx.isProxy()) {
                ctx.setError(new ProxyException("Malformed request" + e.getMessage()));
                return;
            }
            ctx.setError(new InvalidGeminiException(e.getMessage()));
            return;
        }

        String proxyEnv = System.getenv("GEMINI_LITE_PROXY");
        String host;
        int port;

        if(proxyEnv != null && !proxyEnv.isEmpty() && !ctx.isProxy()) {
            String[] parts = proxyEnv.split(":");
            if (parts.length != 2) {
                ctx.setError(new ProxyException("Invalid GEMINI_LITE_PROXY formatting."));
                return;
            }

            host = parts[0];

            try {
                port = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                ctx.setError(new ProxyException("Invalid proxy port number formatting" + e.getMessage()));
                return;
            }
        } else {
            URI uri = ctx.getURI();
            host = uri.getHost();
            port = uri.getPort() == -1 ? GEMINI_LITE_PORT : uri.getPort();

            if (host == null){
                System.err.println("Invalid Gemini URL: " + uri + ". Host not found");
                ctx.setError(new InvalidGeminiException("Host not found"));
                return;
            }
        }

        try {
            Thread.sleep((ctx.getBackoff()));
            ctx.incrementBackoff();
        } catch (InterruptedException e) {
            System.err.println("Error while waiting for Client's backoff interval");
            System.exit(1);
        }

        try {
            Socket upstreamSocket;
            if (ctx.isProxy()) {
                upstreamSocket = new Socket(host, port);
            } else {
                upstreamSocket = new Socket(host, port);
            }
            ctx.setUpstreamSocket(upstreamSocket);
        } catch (IOException e) {
            System.err.println("Status 50: " + e.getMessage() + "\nI/O Error: " + e.getMessage());
            if (ctx.isProxy()) {
                ctx.setError(new ProxyException("Proxy failed to connect to server"));
            } else {
                ctx.setError(e);
            }
        }
        }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();
        return new SendingRequestState();
    }
}
