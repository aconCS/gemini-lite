package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;

import javax.print.URIException;
import java.net.URI;
import java.rmi.ServerError;
import java.util.HashSet;
import java.util.Set;

public class RedirectingState implements ClientState {
    private static final int MAX_REDIRECTS = 5;
    private HashSet<String> visitedPaths;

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
            ctx.setUri(newURI);

            ctx.incrementRedirect();
            visitedPaths.add(path);
            if (ctx.getRedirectCount() > MAX_REDIRECTS) {
                // TODO: clarify if I should even have a limit for redirects, if so write unit test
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
