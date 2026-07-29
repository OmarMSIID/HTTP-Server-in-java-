package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private static final Path PUBLIC_DIR = Paths.get("public").toAbsolutePath().normalize();

    void main() {
        var port = 8081;
        var count = 0;
        System.out.println(PUBLIC_DIR.toString());
        var requestPath = "/index.html";
        System.out.println(requestPath.substring(2));
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("the server listening in port : " + port);
            try (ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor()) {
                while (true) {
                    count++;
                    System.out.println("number of thread : " + count);
                    Socket clienSocket = server.accept();
                    executorService.submit(() -> requestHandler(clienSocket));
                }
            } catch (Exception e) {
                System.out.println("problem in the virtuel thread creation .");

            }
        } catch (IOException e) {
            System.out.println("problem in the http server !!! ");
        }
    }

    public static void requestHandler(Socket client) {
        try (client) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String request = reader.readLine();
            if (request==null || request.isBlank()) {
                return;
            }
            OutputStream out = client.getOutputStream();
            String[] tokens = request.split(" ");
            for (var token : tokens) {
                System.out.println(token);
            }
            if (tokens.length < 2)
                return;
            var requestPath = tokens[1];
            switch (requestPath) {
                case "/":
                    requestPath = "/index.html";
                    break;
                case "/about":
                    requestPath = "/about.html";
                    break;
                case "/projects":
                    requestPath = "/projects.html";
                    break;

            }
            responsePage(requestPath, out);

        } catch (Exception e) {
            System.out.println("exeception on request handling : " + e.getMessage());
        }
    }

    private static String getMimeType(Path path) {
        String fileName = path.getFileName().toString().toLowerCase();
        if (fileName.endsWith(".html") || fileName.endsWith(".htm"))
            return "text/html; charset=UTF-8";
        if (fileName.endsWith(".css"))
            return "text/css; charset=UTF-8";
        if (fileName.endsWith(".js"))
            return "application/javascript; charset=UTF-8";
        if (fileName.endsWith(".png"))
            return "image/png";
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg"))
            return "image/jpeg";
        if (fileName.endsWith(".ico"))
            return "image/x-icon";
        return "application/octet-stream";
        
    }

   private static void errorPage(OutputStream out)throws IOException{
        Path targetPath = Path.of("C:\\Users\\HP\\Desktop\\java\\http-server\\public\\error.html");
        String contentType = getMimeType(targetPath);
        byte[] fileBytes = Files.readAllBytes(targetPath);
        sendRawBytesResponse(out, 200, "200 OK", fileBytes, contentType);
   }

    private static void sendRawBytesResponse(OutputStream out, int statusCode, String statusText, byte[] bodyBytes,
            String contentType) throws IOException {
        String headers = "HTTP/1.1 " + statusText + "\r\n" +
                "Content-Type: " + contentType + "\r\n" +
                "Content-Length: " + bodyBytes.length + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";
        out.write(headers.getBytes());
        out.write(bodyBytes);
        out.flush();
    }

    private static void responsePage(String requestPath,OutputStream out) throws IOException{
         Path targetPath = PUBLIC_DIR.resolve(requestPath.substring(1)).normalize();
            if (!targetPath.startsWith(PUBLIC_DIR)) {
                errorPage(out);
                return;
            }
            if (Files.exists(targetPath) && !Files.isDirectory(targetPath)) {
                String contentType = getMimeType(targetPath);
                byte[] fileBytes = Files.readAllBytes(targetPath);
                sendRawBytesResponse(out, 200, "200 OK", fileBytes, contentType);
            } else {
                //sendResponse(out, 404, "404 Not Found", "<h1>404 Page Not Found</h1>", "text/html");
                errorPage(out);
            }

    }
}
