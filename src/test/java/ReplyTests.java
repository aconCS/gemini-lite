import gemini_lite.io.Reply;
import gemini_lite.io.Request;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests regarding the validity of the server's reply generation
 * The reply generated must match the expected outcome according to the Gemini Protocol
 * 1.
 */
public class ReplyTests {

    @Test
    // Keep reply as received
    public void EncodedReply(){
        String encodedReply = "30 gemini-lite://localhost/%C0%AFevil\r\n";

        Reply reply = null;
        try {
            InputStream inStream = new ByteArrayInputStream(encodedReply.getBytes());
            reply = Reply.parse(inStream);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }

        assertNotNull(reply);
        assertEquals(encodedReply, reply.toString());
    }

    @Test
    // Parse simple input reply
    public void SimpleInputParser() {
        String simpleReply = "11 Password required\r\n";

        Reply reply = null;
        try {
            InputStream inStream = new ByteArrayInputStream(simpleReply.getBytes());
            reply = Reply.parse(inStream);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }

        assertNotNull(reply);
        assertEquals(simpleReply, reply.toString());
    }

    @Test
    // Parse emojis
    public void EmojiParse(){
        String emojiReply = "50 😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎" +
                "😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎" +
                "😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎" +
                "😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎😎\r\n";

        Reply reply = null;
        try {
            InputStream inStream = new ByteArrayInputStream(emojiReply.getBytes());
            reply = Reply.parse(inStream);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }

        assertNotNull(reply);
        assertEquals(emojiReply, reply.toString());
    }


}
