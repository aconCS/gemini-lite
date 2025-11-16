package gemini_lite;

import gemini_lite.io.Reply;
import gemini_lite.io.Request;
import gemini_lite.io.exceptions.GeminiSyntaxException;
import gemini_lite.io.replies.PermFailReply;
import gemini_lite.io.replies.SuccessReply;
import gemini_lite.io.replies.TempFailReply;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;

public class Server {
    private static final int GEMINI_LITE_PORT = 1958;

    public static void main(String[] args)  {
        if (args.length < 1){
            System.err.println("Usage: java target/bcs2110-2025.jar gemini_lite.Server <directory> [<port>]");
            System.exit(1);
        }

        String directory = args[0];
        int port = args.length > 1 ? Integer.parseInt(args[1]) : GEMINI_LITE_PORT;

        File rootDir = new File(directory);
        System.err.println(rootDir.getAbsolutePath());
        validateDirectory(rootDir);


        try {
            new Server().run(rootDir, port);
        } catch (IOException e){
            System.err.println("Fatal: Could not start server on port - " + port + "." + e.getMessage());
            System.exit(1);
        }
    }

    private void run(File directory, int port) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)){
            System.out.println("gemini_lite.Server started. Listening on port " + port + "...\n");

            while(true){
                Socket socket = serverSocket.accept();
                new Thread(() -> handleClient(socket, directory)).start();
            }
        } catch (IOException e) {
            System.err.println("Fatal: Could not bind server to port -> " + port);
            System.exit(1);
        }
    }

    private void handleClient(Socket socket, File rootDir) {
        try (InputStream in = socket.getInputStream();
             OutputStream out = socket.getOutputStream()){

            try {
                Request req = Request.parse(in);
                System.out.println("Incoming Request -> " + req);

                // TODO: ACTUALLY HANDLE VALID REQUESTS
                String relativePath = rootDir.getPath() + req.getUri().getPath();
                System.err.println(relativePath);
                File targetFile = new File(relativePath);
                if (!targetFile.exists()){
                    new PermFailReply(50, "Error: File not found -> " + targetFile.getPath());
                }

                byte[] body = Files.readAllBytes(targetFile.toPath());
                Reply reply = new SuccessReply(20, "text/gemini", body);
                reply.format(out);

            } catch (GeminiSyntaxException e) {
                System.err.println("Protocol error from " + socket.getInetAddress() + "-> " + e.getMessage());
                new TempFailReply(e.getStatusCode(), e.getMessage()).format(out);
            } catch (IOException e) {
                System.err.println("I/O error from " + socket.getInetAddress() + "-> " + e.getMessage());
                new TempFailReply(40, "Temporary server error").format(out);
            }
        } catch (IOException e) {
            System.err.println("Error: Could not connect to client." + e.getMessage());
        }
    }

    private static void validateDirectory(File rootDir){
        if(!rootDir.exists()){
            System.err.println("Error: specified directory does not exist -> " + rootDir);
            System.exit(1);
        }
        if(!rootDir.isDirectory()){
            // TODO: Change this to just printing in a Success Reply all the links in the directory
            System.err.println("Error: specified path is not a directory -> " + rootDir);
            System.exit(1);
        }
        if(!rootDir.canRead()) {
            System.err.println("Error: cannot read specified directory -> " + rootDir);
            System.exit(1);
        }
    }
}
