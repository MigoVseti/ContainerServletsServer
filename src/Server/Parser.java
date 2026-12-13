package Server;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Parser {

    private static final int MAX_LINE_SIZE = 8192;
    private static final int MAX_HEADER_SIZE = 32768;
    private static final int MAX_HEADERS = 100;
    private static final int MAX_BODY_SIZE = 10_000_000;

    public record HttpRequest(
            String method,
            String path,
            String version,
            Map<String, List<String>> headers,
            byte[] body
    ) {}

    public static HttpRequest parse(InputStream input)
            throws IOException {

        // 1. Request Line
        String requestLine = readLine(input, MAX_LINE_SIZE);

        if (requestLine == null) {
            return null;
        }

        String[] parts = requestLine.split(" ", -1);

        if (parts.length != 3 ||
                parts[0].isEmpty() ||
                parts[1].isEmpty() ||
                parts[2].isEmpty()) {
            throw new IOException("Invalid request line");
        }

        String method = parts[0];
        String path = parts[1];
        String version = parts[2];

        if (!version.equals("HTTP/1.1") &&
                !version.equals("HTTP/1.0")) {
            throw new IOException("Unsupported HTTP version");
        }

        // 2. Headers
        Map<String, List<String>> headers =
                new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        int headerSize = 0;
        int headerCount = 0;

        while (true) {
            String line = readLine(input, MAX_LINE_SIZE);

            if (line == null) {
                throw new EOFException("Unexpected end of headers");
            }

            headerSize += line.length() + 2;

            if (headerSize > MAX_HEADER_SIZE) {
                throw new IOException("Headers too large");
            }

            if (line.isEmpty()) {
                break;
            }

            if (++headerCount > MAX_HEADERS) {
                throw new IOException("Too many headers");
            }

            if (line.startsWith(" ") || line.startsWith("\t")) {
                throw new IOException("Obsolete folded header");
            }

            int separator = line.indexOf(':');

            if (separator <= 0) {
                throw new IOException("Invalid header");
            }

            String name = line.substring(0, separator);
            String value = line.substring(separator + 1).trim();

            if (!name.matches("[!#$%&'*+.^_`|~0-9A-Za-z-]+")) {
                throw new IOException("Invalid header name");
            }

            headers.computeIfAbsent(
                    name,
                    key -> new ArrayList<>()
            ).add(value);
        }

        // 3. Determine body length

        if (headers.containsKey("Transfer-Encoding")) {
            throw new IOException(
                    "Transfer-Encoding is not supported"
            );
        }

        if (version.equals("HTTP/1.1") &&
                !headers.containsKey("Host")) {
            throw new IOException("Missing Host header");
        }

        int contentLength = 0;

        List<String> lengths = headers.get("Content-Length");

        if (lengths != null) {
            if (lengths.size() != 1 ||
                    !lengths.get(0).matches("[0-9]+")) {
                throw new IOException("Invalid Content-Length");
            }

            try {
                contentLength = Integer.parseInt(lengths.get(0));
            } catch (NumberFormatException e) {
                throw new IOException("Invalid Content-Length", e);
            }
        }

        if (contentLength > MAX_BODY_SIZE) {
            throw new IOException("Body too large");
        }

        // 4. Read body

        byte[] body = input.readNBytes(contentLength);

        if (body.length != contentLength) {
            throw new EOFException("Incomplete request body");
        }

        return new HttpRequest(
                method,
                path,
                version,
                headers,
                body
        );
    }

    // Reads one CRLF-terminated line
    private static String readLine(
            InputStream input,
            int maxLength
    ) throws IOException {

        ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

        while (true) {
            int b = input.read();

            if (b == -1) {
                if (buffer.size() == 0) {
                    return null;
                }

                throw new EOFException("Incomplete line");
            }

            if (b == '\r') {
                int next = input.read();

                if (next != '\n') {
                    throw new IOException("Invalid CRLF");
                }

                return new String(
                        buffer.toByteArray(),
                        StandardCharsets.ISO_8859_1
                );
            }

            if (b == '\n') {
                throw new IOException("Invalid line ending");
            }

            if (buffer.size() >= maxLength) {
                throw new IOException("Line too long");
            }

            buffer.write(b);
        }
    }
}
