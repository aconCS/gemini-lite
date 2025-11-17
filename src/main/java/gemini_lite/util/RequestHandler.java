package gemini_lite.util;

import gemini_lite.io.Reply;
import gemini_lite.io.Request;

public interface RequestHandler {

    Reply handle(Request request);
}
