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
    // Keep reply as received
    public void EncodedReply(){

    }

    @Test
    // Parse simple input reply
    public void SimpleInputParser() throws IOException {
        String simpleReply = "11 Password required\r\n";

        InputStream inStream = new ByteArrayInputStream(simpleReply.getBytes());
        Reply reply = Reply.parse(inStream);

        assertEquals(simpleReply, reply.toString());
    }

    @Test
    // Parse emojis
    public void EmojiParse() throws IOException {
        String emojiReply = "50 😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎" +
                "😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎" +
                "😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎" +
                "😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎\r\n";

        Reply reply = null;
        try {
            InputStream inStream = new ByteArrayInputStream(emojiReply.getBytes());
            reply = Reply.parse(inStream);
        } catch (Exception ignore) {
            throw ignore;
        }

        assertEquals(emojiReply, reply.toString());
    }


}
