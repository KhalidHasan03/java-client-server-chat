package Server;

import java.io.*;
import java.net.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    private static final int DEFAULT_PORT = 8080;
    private ServerSocket serverSocket;
    static List<UserHandler> user = new ArrayList<>();

//    private static CopyOnWriteArrayList<UsertHandler> clients = new CopyOnWriteArrayList<>();
//    private static Set<String> nicknames = Collections.synchronizedSet(new HashSet<>());

    // Thread-safe list of handlers for broadcasting
    private static CopyOnWriteArrayList<UserHandler> users = new CopyOnWriteArrayList<>();

    // Thread-safe set of nicknames
    private static Set<String> nicknames = Collections.synchronizedSet(new HashSet<>());

    public ChatServer(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("Server Started On Port: " + port);
    }

    public void start(){
        try {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New User Connected: " + socket.getRemoteSocketAddress());
                UserHandler handler = new UserHandler(socket);
                users.add(handler);
                handler.start();
            }
        } catch (IOException e) {
            System.out.println("Server Stoped: " + e.getMessage());
        } finally{
            try {
                serverSocket.close();
            } catch (IOException ignored){

            }
        }
    }


    // Broadcast the message to every User...
    public static void broadcast(String message) {
        for (UserHandler user : users) {
            user.sendMessage(message);
        }
    }

    // To remove the Users and free the nickName Var.
    public static void removeUser(UserHandler user) {
        users.remove(user);
        if(user.getNickname() != null){
            nicknames.remove(user.getNickname());
        }
    }

    //  User List method to make UserList
    public static String userList(){
        synchronized (nicknames) {
            if(nicknames.isEmpty()){
                return "No users connected.";
            }
            return String.join(", ", nicknames);
        }
    }


    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if(args.length >= 1){
           try {
               port = Integer.parseInt(args[0]);
           } catch (NumberFormatException e) {
               System.out.println("Invalid Port. Using Default " + DEFAULT_PORT);
           }
        }
        try {
            ChatServer server = new ChatServer(port);
            server.start();
        } catch (IOException e) {
            System.out.println("Fail to Start Server:  " + e.getMessage());
        }
    }



    /*==============================
        Inner Class of UserHandler
     =============================*/
    private class UserHandler extends Thread {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String nickname;
        private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");

        public UserHandler(Socket socket){
            this.socket = socket;
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
            }
            catch (IOException e) {
                System.err.println("Error Creating stream: " + e.getMessage());
                cleanup();
            }
        }

        public String getNickname() {
            return nickname;
        }

        // Sends a message And BroadCast To the clients
        public void sendMessage(String message) {
            out.println(message);
        }

        @Override  //To inform the compiler that i'm Overriding the SuperClass...
        // run() holo Thread ar Main execution method/ MainMethod.
        public void run() {
            try {
                // Requesting Nickname from User
                out.println("Enter Your NickName: ");
                String requested = in.readLine();
                if(requested == null){
                    cleanup();
                    return;
                }

                // .trim()-> String a kono space thakle ta remove kore dey
                requested = requested.trim();
                synchronized (nicknames) {
                    if(requested.isEmpty()){
                        requested = "User"; //User nickname na dile defaultly User nickname dey
                    }
                    nicknames.add(requested);
                    this.nickname = requested;
                }

                String joinMessage = String.format("[%s] %s Joined the Chat",
                          LocalTime.now().format(dtf), nickname);
                System.out.println(joinMessage);
                broadcast(joinMessage);

            //   Read from User and Act on his Commands
                String line;
                while ((line = in.readLine()) != null) {
                    if(line.equalsIgnoreCase("/quit")){
                        break;
                    } else if (line.equalsIgnoreCase("/list")) {
                        System.out.println("Active Users: " + userList());
                    }
                    else {
                        String message = String.format("[%s] %s: %s", LocalTime.now().format(dtf), nickname, line);
                        System.out.println("Broadcasting: " + message);
                        broadcast(message);
                    }
                }
            } catch (IOException e) {
                System.out.println("Connection Error!! " + nickname + ":" + e.getMessage());
            }
            finally {
                String leaveMessage = String.format("%s Leaved the Chat at [%s]", nickname, LocalTime.now().format(dtf), nickname == null ? "Unknown" : nickname);

                System.out.println(leaveMessage);
                broadcast(leaveMessage);
                removeUser(this);
                cleanup();
            }
        }


        // Safely Input-Output Stream and Socket OFF kore dey
        public void cleanup(){
            if(in != null){
                try {
                    in.close();
                } catch (IOException ignored) {

                }
            }
            if(out != null){
                out.close();
            }
            try{
                if(socket != null && !socket.isClosed()){
                    socket.close();
                }
            } catch (IOException ignored) {}
        }
    }

}
