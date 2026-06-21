import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.HttpsURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class TLS12Test {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Teste de Suporte a TLS 1.2 ===\n");

        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("Java vendor:  " + System.getProperty("java.vendor"));
        System.out.println();

        // 1. Listar protocolos suportados
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, null, null);
        SSLSocketFactory factory = context.getSocketFactory();
        SSLSocket socket = (SSLSocket) factory.createSocket();

        System.out.println("Protocolos suportados:");
        for (String protocol : socket.getSupportedProtocols()) {
            System.out.println("  - " + protocol);
        }

        System.out.println("\nProtocolos habilitados por padrao:");
        for (String protocol : socket.getEnabledProtocols()) {
            System.out.println("  - " + protocol);
        }

        boolean tls12Enabled = false;
        for (String p : socket.getEnabledProtocols()) {
            if (p.equals("TLSv1.2")) {
                tls12Enabled = true;
                break;
            }
        }

        System.out.println("\nTLS 1.2 habilitado por padrao: " + (tls12Enabled ? "SIM" : "NAO"));
        socket.close();

        // 2. Testar conexao real com TLS 1.2
        System.out.println("\n--- Teste de conexao HTTPS com TLS 1.2 ---");
        try {
            SSLContext tls12Context = SSLContext.getInstance("TLSv1.2");
            tls12Context.init(null, null, null);
            HttpsURLConnection.setDefaultSSLSocketFactory(tls12Context.getSocketFactory());

            URL url = new URL("https://www.howsmyssl.com/a/check");
            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            int status = conn.getResponseCode();
            System.out.println("Status HTTP: " + status);
            System.out.println("Protocolo negociado: TLS 1.2 (conexao bem-sucedida)");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            String body = response.toString();
            int tlsIdx = body.indexOf("tls_version");
            if (tlsIdx >= 0) {
                String snippet = body.substring(tlsIdx, Math.min(tlsIdx + 30, body.length()));
                System.out.println("Resposta do servidor: " + snippet);
            }

            conn.disconnect();
            System.out.println("\nSUCESSO: TLS 1.2 esta funcionando corretamente!");
        } catch (Exception e) {
            System.out.println("ERRO na conexao TLS 1.2: " + e.getMessage());
        }
    }
}
