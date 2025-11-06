package gemini_lite.io.replies;

import gemini_lite.engine.states.ClientState;
import gemini_lite.io.Reply;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;

public class RedirectReply extends Reply {
    URI referenceURI;

    /**
     * "" is not valid for redirection
     * @param status
     * @param uriString
     */
    public RedirectReply(int status, String uriString) throws URISyntaxException {
        super(status, uriString);
        this.referenceURI = new URI(uriString);
    }

    @Override
    public void format(OutputStream out) throws IOException {
        writeHeader(out);
    }

    @Override
    public void handle(ClientState state) {

    }
}
