package gemini_lite;

import gemini_lite.io.Request;
import gemini_lite.io.exceptions.GeminiException;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private static final int GEMINI_LITE_PORT = 1958;

    public static void main(String[] args) throws IOException {
        if (args.length < 1){
            System.err.println("Usage: java target/bcs2110-2025.jar gemini_lite.Server <directory> [<port>]");
            System.exit(1);
        }

        String directory = args[0];
        int port = args.length > 1 ? Integer.parseInt(args[1]) : GEMINI_LITE_PORT;
        Server server = new Server();
        server.run(directory, port);
    }

    private void run(String directory, int port) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)){
            System.out.println("gemini_lite.Server started. Listening on port " + port + "...");
            Socket socket = serverSocket.accept();
            System.out.println("Client connected on port " + port + ".");
            boolean flag = true;
            while(flag){
                // TODO: temporary implementation before state machine is introduced.
                Request req  = Request.parse(socket.getInputStream());
                System.out.println(req);
            }
            System.out.println("exiting hehe");
        } catch (IOException e) {
            throw new GeminiException(59, "Haven't decided what exception to throw yet");
        }
    }
}
