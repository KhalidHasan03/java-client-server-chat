package Server;

import Utils.TimeStampUtil;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.format.DateTimeFormatter;


public class UserHandler extends Thread {

    private Socket socket;
    private ChatServer server;
    private BufferedReader in;  //(in)-> user ar theke input data read kore...
    private PrintWriter out;  //(out)-> user ke Data pathay
    private String nickname;
    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");

//    Jokhon e User Connect hobe tokhon ai Constructor Call hoy...
    public UserHandler(Socket socket) {
        this.socket = socket;
        this.server = server;

        try{
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(), true);
        }
        catch(IOException e){
            System.out.println("Error !! Creating Stream: " + e.getMessage());
            cleanup();
        }

    }

    public String getNickName(){
        return nickname;
    }


    //  BroadCast Method theke ai method call hobe...
    public void SendMessage(String message){  //Over a network connection, Aita message send korte use hoy(Client-Server-Client)
        out.println(message);
    }


    public void run() {

       // Request for Nick name
        try{
            out.println("Enter Your Nickname:");
            String requested = in.readLine();
            if(requested == null) {
                cleanup();
                return;
            }
            this.nickname = requested;

//      Join Message Broadcast
            String joinMessage = String.format("[%s] %s Joined The Chat",nickname, TimeStampUtil.now());
            server.broadcast(joinMessage);


//      Incoming Message Handle
            String line;
            while((line = in.readLine()) != null){
                line = line.trim();

                if(line.equalsIgnoreCase("/quit")){
                    break;
                } else if (line.equalsIgnoreCase("/list")) {
                    out.println("Active Users: " + server.userList());
                }
                else if(!line.isEmpty()){
                    String message = String.format("[%s] %s %s",nickname,TimeStampUtil.now(),line);
                    server.broadcast(message);
                }
            }
        }
        catch(IOException e){
            System.err.println("Error !! Sending Message Error: " + e.getMessage());
        }
        finally {
            cleanup();
        }

    }


    private void cleanup(){
//  For Close IS(Input Stream)
        if(in != null){
            try{
                in.close();
            }
            catch(Exception ignored){
            }
        }

//  Close OS(Output Stream)
        try{
            if(out != null){
                out.close();
            }
        } catch (Exception ignored){

        }

//  For close Socket :)
        try {
            if(socket != null && !socket.isClosed()){
                socket.close();
            }
        }catch(Exception ignored){

        }

    }
}
