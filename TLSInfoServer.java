import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class TLSInfoServer {

    private static final Set<String> RECOMMENDED_CIPHERS = new HashSet<String>(Arrays.asList(
        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384",
        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
        "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384",
        "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256"
    ));

    private static final Set<String> INSECURE_KEYWORDS = new HashSet<String>(Arrays.asList(
        "RC4", "DES", "3DES", "MD5", "NULL", "EXPORT", "anon", "DES40", "RC2"
    ));

    private static boolean isInsecure(String cipher) {
        for (String keyword : INSECURE_KEYWORDS) {
            if (cipher.contains(keyword)) return true;
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/tls", new com.sun.net.httpserver.HttpHandler() {
            public void handle(HttpExchange exchange) throws IOException {
                if (!"GET".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }

                try {
                    SSLContext context = SSLContext.getInstance("TLSv1.2");
                    context.init(null, null, null);
                    SSLSocketFactory factory = context.getSocketFactory();
                    SSLSocket socket = (SSLSocket) factory.createSocket();

                    socket.setEnabledProtocols(new String[]{"TLSv1.2"});

                    StringBuilder json = new StringBuilder();
                    json.append("{\n");
                    json.append("  \"java_version\": \"").append(System.getProperty("java.version")).append("\",\n");
                    json.append("  \"java_vendor\": \"").append(System.getProperty("java.vendor")).append("\",\n");

                    json.append("  \"supported_protocols\": [");
                    String[] supported = socket.getSupportedProtocols();
                    for (int i = 0; i < supported.length; i++) {
                        json.append("\"").append(supported[i]).append("\"");
                        if (i < supported.length - 1) json.append(", ");
                    }
                    json.append("],\n");

                    json.append("  \"enabled_protocols\": [");
                    String[] enabled = socket.getEnabledProtocols();
                    for (int i = 0; i < enabled.length; i++) {
                        json.append("\"").append(enabled[i]).append("\"");
                        if (i < enabled.length - 1) json.append(", ");
                    }
                    json.append("],\n");

                    boolean tls12 = false;
                    for (String p : enabled) {
                        if ("TLSv1.2".equals(p)) { tls12 = true; break; }
                    }
                    json.append("  \"tls_1_2_enabled_by_default\": ").append(tls12).append(",\n");

                    // Recommended ciphers
                    json.append("  \"recommended_ciphers\": [\n");
                    String[] allCiphers = socket.getEnabledCipherSuites();
                    boolean firstRec = true;
                    for (String c : allCiphers) {
                        if (RECOMMENDED_CIPHERS.contains(c)) {
                            if (!firstRec) json.append(",\n");
                            json.append("    \"").append(c).append("\"");
                            firstRec = false;
                        }
                    }
                    json.append("\n  ],\n");

                    // Secure ciphers
                    json.append("  \"secure_ciphers\": [\n");
                    boolean firstSec = true;
                    for (String c : allCiphers) {
                        if (!isInsecure(c) && !c.contains("EMPTY")) {
                            if (!firstSec) json.append(",\n");
                            json.append("    \"").append(c).append("\"");
                            firstSec = false;
                        }
                    }
                    json.append("\n  ],\n");

                    // Insecure ciphers
                    json.append("  \"insecure_ciphers\": [\n");
                    boolean firstIns = true;
                    for (String c : allCiphers) {
                        if (isInsecure(c)) {
                            if (!firstIns) json.append(",\n");
                            json.append("    \"").append(c).append("\"");
                            firstIns = false;
                        }
                    }
                    json.append("\n  ]\n");

                    json.append("}");

                    socket.close();

                    byte[] response = json.toString().getBytes("UTF-8");
                    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
                    exchange.sendResponseHeaders(200, response.length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response);
                    os.close();
                } catch (Exception e) {
                    String error = "{\"error\": \"" + e.getMessage() + "\"}";
                    byte[] response = error.getBytes("UTF-8");
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(500, response.length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response);
                    os.close();
                }
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Servidor rodando em http://localhost:" + port + "/tls");
        System.out.println("Pressione Ctrl+C para parar.");
    }
}
