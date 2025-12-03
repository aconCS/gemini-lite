package gemini_lite.client_engine.states;

import gemini_lite.client_engine.ClientContext;
import gemini_lite.io.exceptions.InvalidGeminiException;
import gemini_lite.util.ReplyUtils;

import java.io.IOException;
import java.net.URI;
import java.rmi.ServerError;
import java.util.HashSet;

public class RedirectingState implements ClientState {
    private static final int MAX_REDIRECTS = 5;
    private final HashSet<String> visitedPaths = new HashSet<>();

    @Override
    public void handle(ClientContext ctx) {
        String path = ctx.getReply().getMeta();

        if (visitedPaths.contains(path)){
            // TODO: Write unit test for this
            Exception e = new IllegalStateException("Loop detected while redirecting");
            System.err.println(e.getMessage());
            ctx.setError(e);
            return;
        }

        if (path == null || path.isEmpty()) {
            Exception e = new IllegalArgumentException("Redirection URI is missing");
            System.err.println(e.getMessage());
            ctx.setError(e);
            return;
        }

        try {
            URI currURI = ctx.getURI();
            URI newURI = currURI.resolve(path);

            try {
                ReplyUtils.validateURI(newURI);
            } catch (IOException e) {
                System.err.println("Invalid redirect: " + e.getMessage());
                ctx.setError(e);
                return;
            }

            ctx.setUri(newURI);

            ctx.incrementRedirect();
            visitedPaths.add(path);
            if (ctx.getRedirectCount() > MAX_REDIRECTS) {
                Exception e = new IllegalStateException("Too many redirects.");
                System.err.println(e.getMessage());
                ctx.setError(e);
            }
        } catch (Exception e) {
            System.err.println("Error validating redirected path");
            ctx.setError(e);
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();
        return new ConnectingState();
    }
}
