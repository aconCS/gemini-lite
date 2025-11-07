package gemini_lite.io.replies;

import gemini_lite.engine.states.ClientState;
import gemini_lite.io.Reply;
import gemini_lite.io.exceptions.GeminiSyntaxException;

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
    public RedirectReply(int status, String uriString) throws GeminiSyntaxException {
        super(status, uriString);
        try {
            this.referenceURI = new URI(uriString);
        } catch (URISyntaxException e){
            throw new GeminiSyntaxException(59, "Failed to parse URL");
        }
    }

    @Override
    public void format(OutputStream out) throws IOException {
        writeHeader(out);
    }

    @Override
    public String toString() {
        return "";
    }

    @Override
    public void handle(ClientState state) {

    }
}
