package gemini_lite.util.request_handler;

import gemini_lite.io.Reply;
import gemini_lite.io.Request;

public interface RequestHandler {

    Reply handle(Request request);
}
