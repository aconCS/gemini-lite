import gemini_lite.io.Reply;
import gemini_lite.io.Request;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests regarding the validity of the server's reply generation
 * The reply generated must match the expected outcome according to the Gemini Protocol
 * 1.
 */
public class ReplyTests {

    @Test
    public void SimplePassword() throws IOException {
        String simpleReply = "11 Password required\r\n";
        InputStream stream = new ByteArrayInputStream(simpleReply.getBytes());

        Reply reply = Reply.parse(stream);

        assertEquals(simpleReply, reply.toString());
    }
}
