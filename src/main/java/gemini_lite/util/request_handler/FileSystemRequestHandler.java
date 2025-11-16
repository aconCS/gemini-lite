package gemini_lite.util.request_handler;

import gemini_lite.io.Reply;
import gemini_lite.io.Request;

import java.nio.file.Path;

public class FileSystemRequestHandler implements RequestHandler {


    private final Path root;

    public FileSystemRequestHandler(Path root){
        this.root = root.normalize().toAbsolutePath();
    }

    /**
     *
     * @param request
     * @return
     */
    @Override
    public Reply handle(Request request) {

        // Validate request path

        // Prevent null bytes

        // Normalize to help notice if malicious client tries to escape root path

        // Check if root has been escaped

        // Check existence

        // If directory return contained files + check for trailing '/' and redirect if necessary

        // Check permissions

        // Read file

        // Determine MIME type

        // Success Response

        // catch statement for Temporary failures

        // catch statement for Permanent failures

        return null;
    }

}
