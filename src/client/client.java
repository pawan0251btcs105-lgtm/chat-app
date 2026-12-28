package client;
import java.io.*;
import java.net.Socket;
import java.util.*;
public  class client{
    public static void main(String[] args)throws IOException {
        Scanner Sc = new Scanner(System.in);
        Socket s = new Socket("localhost" , 5000);
        System.out.println("connected");
        BufferedReader b = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter p = new PrintWriter(s.getOutputStream(),true);
        Thread recieve = new Thread(()->{
            try{
                String msg;
                while((msg = b.readLine())!=null){
                    System.out.println(msg);
                }
            }
            catch(IOException e){
                
            }
        });
        recieve.start();
        while(Sc.hasNextLine()){
            String msg = Sc.nextLine();
            if(msg.equalsIgnoreCase("exit")){
                break;
            }
            p.println(msg);

        }
    }
}