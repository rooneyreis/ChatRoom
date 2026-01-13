import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class ClientHandler implements Runnable {
    public static ArrayList<ClientHandler> clientHandlers = new ArrayList<>();
    private Socket socket;
    private BufferedReader in;
    private BufferedWriter out;
    private String clientUsername;

    public ClientHandler(Socket socket){
        try {
            this.socket = socket;
            this.out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.clientUsername = in.readLine();
            clientHandlers.add(this);
            broadcastMsg("Servidor: "+ clientUsername + " conectado");
        } catch (IOException e) {
           closeEverything(socket, in, out);
        }

    }

    @Override
    public void run() {
        String msgClient;

        while(socket.isConnected()){
            try{
                msgClient = in.readLine();
                broadcastMsg(msgClient);
            } catch (IOException e) {
                closeEverything(socket, in, out);
                break;
            }
        }

    }

    public void broadcastMsg(String msgToSend){
        for (ClientHandler clientHandler : clientHandlers){
            try{
                if(!clientHandler.clientUsername.equals(clientUsername)){
                    clientHandler.out.write(msgToSend);
                    clientHandler.out.newLine();
                    clientHandler.out.flush();
                }
            } catch (IOException e){
                closeEverything(socket, in, out);
            }
        }

    }

    public void removeClient(){
        clientHandlers.remove(this);
        broadcastMsg("Servidor: " + clientUsername + "desconectado");
    }

    public void closeEverything(Socket Socket, BufferedReader in, BufferedWriter out){
        removeClient();
        try{
            if(in != null){
                in.close();
            }
            if(out != null){
                out.close();
            }
            if(socket != null){
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
