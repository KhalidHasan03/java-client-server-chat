package Users;

import java.io.*;
import java.net.*;
import java.time.*;
import java.util.Scanner;

import static Server.ChatServer.userList;


public class ChatUser {
    private String hostname;
    private int port;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public ChatUser(String hostname, int port) {
        this.hostname = hostname;
        this.port = port;
    }

    public void start() {
        try {
            socket = new Socket(hostname, port);
            System.out.println("Connected to " + hostname + ":" + port);

            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            Scanner  scanner = new Scanner(System.in);

            // Read the prompt for nickname
            String prompt = in.readLine();
            if(prompt != null){
                System.out.println(prompt + " ");
            }
            String nickname = scanner.nextLine();
            out.println(nickname); // SendNickname to the server...

            // Starting Listener thread to print Incoming message
            Thread listener = new Thread(new ServerListener());
            listener.start();

            System.out.println("You Can now Type Messages, Commands: /list, /quit ");

            // Send Input to Server(Main Loop)
            while (true) {
                String message = scanner.nextLine();
                out.println(message);
                if(message.equals("/quit")) {
                    break;
                }
                else if(message.equals("/list")) {
                    out.println("Active Users: " + userList());
                }

            }
            scanner.close();
            close();

        } catch (IOException e){
            System.err.println("Unable to connect: " + e.getMessage());
        }
    }

    private void close() {
        try {
            if(in != null) {
                in.close();
            }
        } catch (IOException ignored) {

        }
        if(out != null) {
            out.close();
        }
        try{
            if(socket != null && !socket.isClosed()) {
                socket.close();
            }
        }catch(IOException ignored) {

        }
        System.out.println("DisConnected.");
    }


    // For Listen the Server's Message
    private class ServerListener implements Runnable {
        @Override
        public void run() {
            try{
                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println(line);
                }
            }
            catch (IOException e){
                System.err.println("Lost connection with Server. ");
            }
            finally {
                close();
            }
        }
    }


    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 8080;
        if(args.length >= 1){
            hostname = args[0];
        }
        if(args.length >= 2){
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e){
                System.out.println("Invalid port number, Using Default Port: 8080 ");
            }
        }

        ChatUser chatUser = new ChatUser(hostname, port);
        chatUser.start();
    }
}
