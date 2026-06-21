import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

public class CipherCheck {
    public static void main(String[] args) throws Exception {
        SSLContext ctx = SSLContext.getInstance("TLSv1.2");
        ctx.init(null, null, null);
        SSLSocket s = (SSLSocket) ctx.getSocketFactory().createSocket();
        System.out.println("=== Ciphers habilitados com TLS 1.2 ===");
        for (String c : s.getEnabledCipherSuites()) {
            System.out.println(c);
        }
        System.out.println("\n=== GCM ciphers suportados ===");
        for (String c : s.getSupportedCipherSuites()) {
            if (c.contains("GCM")) System.out.println(c);
        }
        s.close();
    }
}
