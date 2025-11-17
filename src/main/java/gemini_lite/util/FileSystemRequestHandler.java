package gemini_lite.util;

import gemini_lite.io.Reply;
import gemini_lite.io.Request;
import gemini_lite.io.replies.PermFailReply;
import gemini_lite.io.replies.SuccessReply;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileSystemRequestHandler implements RequestHandler {

    private final Path root;

    public FileSystemRequestHandler(Path root){
        this.root = root.normalize().toAbsolutePath();
    }

    @Override
    public Reply handle(Request request) {
        URI uri = request.getUri();

        // Make path relative to root and normalize to help notice if malicious client tries to escape root path
        String rawPath = uri.getPath();

        if (rawPath.startsWith("/")){
            rawPath = rawPath.substring(1);
        }

        Path path = root.resolve(rawPath).normalize();

        System.err.println(root);
        System.err.println(path);

        // Check if root has been escaped
        if (!path.startsWith(root)){
            return new PermFailReply(59, "Request attempted to escape root directory.");
        }

        // Check existence
        File target = path.toFile();
        if (!target.exists()) {
            return new PermFailReply(51, "Target file not found.");
        }

        // Check permissions
        if (!target.canRead()) {
            return new PermFailReply(53, "Permission denied for target file.");
        }

        // If directory return contained files
        if (target.isDirectory()) {
            return handleDirectory(target);
        }

        // Read file
        byte[] body;
        try {
             body = Files.readAllBytes(path);
        } catch (IOException e) {
            // TODO: Ask if to throw PermFail or TempFail and which status code.
            return new PermFailReply(40, "Error while reading target file");
        }

        // Determine MIME type
        String mime;
        if (target.getName().endsWith(".gmi")) {
            mime = "text/gemini";
        } else {
            try {
                mime = Files.probeContentType(path);
                if (mime == null ) {
                    mime = "application/octet-stream";
                }
            } catch (IOException e) {
                mime = "application/octet-stream";
            }
        }

        // Success Response
        return new SuccessReply(20, mime, body);
    }

    private Reply handleDirectory(File target){
        File[] files = target.listFiles();
        if (files == null) {
            return new PermFailReply(53, "Cannot read directory's contents.");
        }

        if (files.length == 0) {
            String body = "Empty directory";
            return new SuccessReply(20, "text/gemini", body.getBytes());
        }

        StringBuilder contents = new StringBuilder();

        for (File file : files) {
            String name = file.getName();
            if (file.isDirectory()) {
                contents.append("=> ").append(name).append("/\n");
            } else {
                contents.append("=> ").append(name).append("\n");
            }
        }

        return new SuccessReply(20, "text/gemini", contents.toString().getBytes());
    }

}
