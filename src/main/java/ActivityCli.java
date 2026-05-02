import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;

class ActivityCli {

  static String github_base_url = "https://api.github.com";
  public static void main(String[] args){

    if(args.length == 0){
      System.out.println("command not provided");
      System.out.println("Usage: ActivityCli.java <command> <username>");
      System.out.println("Use: 'ActivityCli help' to get sample usage commands");
      return;
    }

    String command = args[0];
    if ("help".equals(command)){
      resolveHelpCommand();
      return;
    }

    if(args.length < 2){
      System.out.println("Username must be provided with command");
      return;
    }

    String username = args[1];

  try{
     switch(command){
        case "repository" -> {
          resolveGetRepository(username);
        }
      }
  }catch(Exception error){
    System.out.println("error occured: " +error);
  }
    
  }


  static void resolveHelpCommand(){
    System.out.println("Github Activity CLI");
    System.out.println("Get Activity of provided github username");
    System.out.println("Usage: ActivityCli <command> <username>");
    System.out.println("Sample Usage: ActivityCli repository <username>");
    System.out.println("Commands :");
    System.out.println("repository   Get a list of all user repository");
  }


  static void resolveGetRepository(String username) throws Exception{
    if(username == null || username.isBlank()){
      throw new IllegalArgumentException("Username must not be empty or null");
    }

    System.out.printf("retrieving user %s repositories.... \n", username);
    String query_url = String.format("%s/users/%s/events",github_base_url, username); 

    HttpClient client = HttpClient.newHttpClient();
    HttpRequest request =  HttpRequest.newBuilder()
    .uri(URI.create(query_url))
    .GET()
    .build();

    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

    if(response.statusCode() != 200){
      System.out.println("reques to retrieve user repositories failed with status code:"+ response.statusCode());
      System.out.println(response.body());
      return;
    }

    ObjectMapper mapper = new ObjectMapper()
    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);


    GithubEvent[] result = mapper.readValue(response.body(), GithubEvent[].class);

    System.out.println("This are the repository");
    for(GithubEvent event: result){
        System.out.println(event);
    } 
  }
}


record GithubEvent(
long id,
String type,
GithubEventActor actor,
GithubRepo repo
){}

record GithubEventActor(
long id,
String login,
String display_login,
String query_url
){}


record GithubRepo(
long id,
String name
){}