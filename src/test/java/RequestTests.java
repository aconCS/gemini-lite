import gemini_lite.exceptions.GeminiException;
import gemini_lite.io.Request;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

public class RequestTests {
    @Test
    // Valid URI
    public void testValidURI() throws IOException {
        String validURI = "gemini-lite://demo.svc.leastfixedpoint.nl/\r\n";
        InputStream stream = new ByteArrayInputStream(validURI.getBytes());

        Request req = Request.parseFrom(stream);

        assertEquals("gemini-lite://demo.svc.leastfixedpoint.nl/", req.getUri().toString());
    }

    @Test
    // URI size > 1024 bytes
    public void testLongURI(){
        StringBuilder sb = new StringBuilder();
        String validURI = "gemini-lite://demo.svc.leastfixedpoint.nl/";
        sb.append(validURI);

        while(sb.length()<=1026) sb.append("a");

        sb.append("\r\n");

        InputStream in = new ByteArrayInputStream(sb.toString().getBytes());

        GeminiException longURIException = assertThrows(GeminiException.class, () -> {
            Request.parseFrom(in);
        });
        assertEquals("Request exceeds 1024 bytes",  longURIException.getMessage());
        assertEquals(59, longURIException.getStatusCode());
    }
    @Test
    // URI with userinfo portion
    public void testUserInfoURI(){

    }
    @Test
    // URI with fragment
    public void testFragmentURI(){

    }
    @Test
    // URI path normalization
    public void testPathNormalization(){

    }
}
