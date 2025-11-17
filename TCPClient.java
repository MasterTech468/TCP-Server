import java.io.*;
import java.net.*;

/**
 * TCP Client Example
 * 
 * This client connects to a TCP server on localhost:8080
 * It sends user input to the server and displays responses
 * Features:
 * - Interactive console input
 * - Real-time server communication
 * - Proper resource cleanup
 */
public class TCPClient {
    // Server configuration
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8080;
    
    public static void main(String[] args) {
        System.out.println("TCP Client starting...");
        System.out.println("Connecting to server: " + SERVER_HOST + ":" + SERVER_PORT);
        
        // Try-with-resources for automatic resource management
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(
                      new InputStreamReader(socket.getInputStream()));
             BufferedReader consoleInput = new BufferedReader(
                      new InputStreamReader(System.in))) {
            
            System.out.println("Successfully connected to server!");
            System.out.println("Type your messages (type 'exit' to quit):");
            
            String userInput;
            // Read user input from console
            while ((userInput = consoleInput.readLine()) != null) {
                // Send message to server
                out.println(userInput);
                System.out.println("Sent to server: " + userInput);
                
                // Read server response
                String serverResponse = in.readLine();
                if (serverResponse != null) {
                    System.out.println("Server response: " + serverResponse);
                }
                
                // Check for exit condition
                if ("exit".equalsIgnoreCase(userInput)) {
                    System.out.println("Disconnecting from server...");
                    break;
                }
                
                System.out.print("Enter next message: ");
            }
            
        } catch (UnknownHostException e) {
            System.err.println("Error: Unknown host '" + SERVER_HOST + "'");
            System.err.println("Make sure the server is running on the correct hostname");
        } catch (IOException e) {
            System.err.println("I/O Error: " + e.getMessage());
            System.err.println("Check if server is running and accessible");
        }
        
        System.out.println("Client terminated");
    }
}