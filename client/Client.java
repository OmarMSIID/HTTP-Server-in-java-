package client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Version;

public class Client {
    void main(){
        try(HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()){
            HttpRequest request = HttpRequest.newBuilder()
                                  .uri(URI.create("http://localhost:8081"))
                                  .GET()
                                  .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("------- result of the request -----------");
            System.out.println("header : "+response.headers().map());
            System.out.println("body : "+response.body());
            
        }catch(Exception e){
            System.out.println("Error in the Http client : "+e.getMessage());
        }
    }
}
