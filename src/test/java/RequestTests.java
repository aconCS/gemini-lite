import gemini_lite.io.exceptions.GeminiSyntaxException;
import gemini_lite.io.Request;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

public class RequestTests {
    @Test
    // Valid URI
    public void testValidURI() throws IOException {
        String validURI = "gemini-lite://demo.svc.leastfixedpoint.nl/\r\n";
        InputStream stream = new ByteArrayInputStream(validURI.getBytes());

        Request req = Request.parse(stream);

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

        InputStream stream = new ByteArrayInputStream(sb.toString().getBytes());

        GeminiSyntaxException longURIException = assertThrows(GeminiSyntaxException.class, () -> {
            Request.parse(stream);
        });
        // Question for Dr. Tony because these unit tests are dependent on the Exception Implementation
        assertEquals("Request exceeds 1024 bytes",  longURIException.getMessage());
        assertEquals(59, longURIException.getStatusCode());
    }
    @Test
    // URI with userinfo portion
    public void testUserInfoURI() throws IOException {
        String validURI = "gemini-lite://acon:psswd@demo.svc.leastfixedpoint.nl/\r\n";
        InputStream stream = new ByteArrayInputStream(validURI.getBytes());

        GeminiSyntaxException longURIException = assertThrows(GeminiSyntaxException.class, () -> {
            Request.parse(stream);
        });
        // Question for Dr. Tony because these unit tests are dependent on the Exception Implementation
        assertEquals("URI must not contain userinfo",  longURIException.getMessage());
        assertEquals(59, longURIException.getStatusCode());
    }

    @Test
    // URI with fragment
    public void testFragmentURI(){
        String validURI = "gemini-lite://demo.svc.leastfixedpoint.nl#iamafragment/\r\n";
        InputStream stream = new ByteArrayInputStream(validURI.getBytes());

        GeminiSyntaxException longURIException = assertThrows(GeminiSyntaxException.class, () -> {
            Request.parse(stream);
        });
        // Question for Dr. Tony because these unit tests are dependent on the Exception Implementation
        assertEquals("URI must not contain fragment",  longURIException.getMessage());
        assertEquals(59, longURIException.getStatusCode());
    }

    @Test
    // URI path normalization
    public void testPathNormalization() throws IOException {
        String validURI = "gemini-lite://demo.svc.leastfixedpoint.nl\r\n";
        InputStream stream = new ByteArrayInputStream(validURI.getBytes());

        Request req = Request.parse(stream);

        assertEquals("gemini-lite://demo.svc.leastfixedpoint.nl/", req.getUri().toString());
    }

    @Test
    // Test OutputStream writing
    public void testOutputStream() throws IOException {
        String validURI = "gemini-lite://demo.svc.leastfixedpoint.nl/\r\n";
        InputStream stream = new ByteArrayInputStream(validURI.getBytes());
        OutputStream out = new ByteArrayOutputStream();

        Request req = Request.parse(stream);
        req.format(out);

        assertEquals(out.toString(), req.toString());
    }
}
