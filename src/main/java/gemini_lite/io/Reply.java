package gemini_lite.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public abstract class Reply {
    protected final int statusCode;
    protected final String meta;

    public Reply(int statusCode, String meta) {
        this.statusCode = statusCode;
        this.meta = meta;
    }

    // Getter methods
    public int getStatusCode() { return statusCode; }
    public String getMeta() { return meta; }

    public abstract void format(OutputStream out) throws IOException;
    public static void parse(InputStream input) throws IOException{

    }
    // TODO: Decide how the state will be passed to the handle method
    public abstract void handle(String state);
}