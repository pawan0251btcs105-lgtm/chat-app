package server;

import java.io.*;
import java.net.*;

public class server {
    static void forward(Socket sender , Socket reciever)throws IOException{
        BufferedReader in = new BufferedReader(new InputStreamReader(sender.getInputStream()));
        PrintWriter out = new PrintWriter(reciever.getOutputStream(),true);
        String msg;
        while((msg = in.readLine())!=null){
            out.println(msg);
            if(out.checkError()){
                break;
            }
        }
        sender.close();
        reciever.close();
    }

    public static void main(String[] args) throws IOException {
        ServerSocket ss = new ServerSocket(5000);
        Socket c1 = ss.accept();
        System.out.println("client1 connected");
        Socket c2 = ss.accept();
        System.out.println("client  connected");
        Thread t1 = new Thread(() -> {
            try {
                forward(c1, c2);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        Thread t2 = new Thread(() -> {
            try {
                forward(c2, c1);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        t1.start();
        t2.start();

    }
}