import java.nio.file.Path;

/**
 * Entry point for local web mode.
 */
public class WebMain {
    public static void main(String[] args) {
        int port = 8080;
        String value = System.getenv("AS_DOUAN_WEB_PORT");
        if (value != null && !value.trim().isEmpty()) {
            try {
                port = Integer.parseInt(value.trim());
            } catch (NumberFormatException ignored) {
                port = 8080;
            }
        }

        try {
            WebServer server = new WebServer(port, Path.of("web").toAbsolutePath().normalize());
            server.start();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
