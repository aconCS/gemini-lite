package gemini_lite.client_engine.states;

import gemini_lite.client_engine.ClientContext;

import java.net.URI;
import java.util.HashSet;

public class RedirectingState implements ClientState {
    private static final int MAX_REDIRECTS = 5;
    private final HashSet<String> visitedPaths = new HashSet<>();

    @Override
    public void handle(ClientContext ctx) {
        String path = ctx.getReply().getMeta();

        if (visitedPaths.contains(path)){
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
            URI normalizedURI = currURI.resolve(path);

            URI newURI = new URI(
                    normalizedURI.getScheme(),
                    null,
                    normalizedURI.getHost(),
                    normalizedURI.getPort(),
                    normalizedURI.getPath(),
                    normalizedURI.getQuery(),
                    null
            );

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
