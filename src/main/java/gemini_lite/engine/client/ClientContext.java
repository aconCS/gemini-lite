package gemini_lite.engine.client;

import gemini_lite.io.Reply;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.URI;

public class ClientContext {
    URI uri;
    Reply reply;
    Socket socket;
    long backoff = 250; // In Milliseconds
    Exception error;
    int redirectCount;
    String userInput; // CLI arg[1] optional input
    InputStream inStream;
    OutputStream outStream;

    public ClientContext(URI uri){
        this.uri = uri;
        redirectCount = 0;
    }

    // Setter & Getters
    public void setSocket(Socket socket) throws IOException {
        this.socket = socket;
        this.inStream = socket.getInputStream();
        this.outStream = socket.getOutputStream();
    }
    public void setUserInput(String userInput) {
        if (userInput == null ) {
            this.userInput = userInput;
            return;
        }

        this.userInput = userInput.replace(" ", "%20");
    }
    public void setUri(URI uri) { this.uri = uri; }
    public void setReply(Reply reply) { this.reply = reply; }
    public void setError(Exception e) { this.error = e; }
    public void incrementRedirect() { this.redirectCount++; }
    public void incrementBackoff() { this.backoff *= 2; }

    public URI getURI() { return uri; }
    public String getUserInput() { return userInput; }
    public Socket getSocket() { return socket; }
    public InputStream getInputStream() { return inStream; }
    public OutputStream getOutputStream() { return outStream; }
    public Reply getReply() { return reply; }
    public boolean hasError() { return error != null; }
    public int getRedirectCount() { return redirectCount; }
    public Exception getError() { return error; }
    public long getBackoff() { return backoff; }
}
