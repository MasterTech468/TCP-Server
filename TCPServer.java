import java.io.*;
import java.net.*;

/**
 * TCP Server Example
 * 
 * This server listens for incoming TCP connections on port 8080.
 * It handles each client connection in a separate thread.
 * Features:
 * - Multi-threaded client handling
 * - Echo server functionality (converts input to uppercase)
 * - Proper resource management with try-with-resources
 */
public class TCPServer {
    // Server port number
    private static final int PORT = 8080;
    
    public static void main(String[] args) {
        System.out.println("Starting TCP Server on port " + PORT + "...");
        
        // Try-with-resources ensures ServerSocket is closed automatically
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started successfully. Waiting for clients...");
            
            // Infinite loop to accept multiple client connections
            while (true) {
                // Accept incoming client connection (blocks until client connects)
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress().getHostAddress());
                
                // Create and start a new thread to handle this client
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clientHandler.start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * ClientHandler class - Handles individual client connections in separate threads
     */
    static class ClientHandler extends Thread {
        private Socket clientSocket;
        
        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }
        
        @Override
        public void run() {
            // Try-with-resources for automatic stream closing
            try (BufferedReader in = new BufferedReader(
                      new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter out = new PrintWriter(
                      clientSocket.getOutputStream(), true)) { // auto-flush enabled
                
                System.out.println("Thread started for client: " + 
                                  clientSocket.getInetAddress().getHostAddress());
                
                String clientMessage;
                // Read messages from client until null (client disconnects) or "exit"
                while ((clientMessage = in.readLine()) != null) {
                    System.out.println("Received from client: " + clientMessage);
                    
                    // Process the message (convert to uppercase)
                    String response = "SERVER: " + clientMessage.toUpperCase();
                    
                    // Send response back to client
                    out.println(response);
                    System.out.println("Sent to client: " + response);
                    
                    // Check for exit command
                    if ("exit".equalsIgnoreCase(clientMessage)) {
                        System.out.println("Client requested disconnect");
                        break;
                    }
                }
            } catch (IOException e) {
                System.err.println("Error handling client: " + e.getMessage());
            } finally {
                // Ensure socket is closed even if exceptions occur
                try {
                    if (clientSocket != null && !clientSocket.isClosed()) {
                        clientSocket.close();
                        System.out.println("Client connection closed");
                    }
                } catch (IOException e) {
                    System.err.println("Error closing socket: " + e.getMessage());
                }
            }
        }
    }
}