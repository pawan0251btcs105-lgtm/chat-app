package server;

import java.io.*;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;

public class server {

    static ConcurrentHashMap<String, PrintWriter> users =
        new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {

        ServerSocket ss = new ServerSocket(5000);

        System.out.println("Server started");

        while (true) {

            Socket socket = ss.accept();

            ClientHandler obj = new ClientHandler(socket);

            Thread t = new Thread(obj);

            t.start();
        }
    }
}

class ClientHandler implements Runnable {

    Socket socket;
    String username;
    String receiver;
    PrintWriter out;

    ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try {

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

            out = new PrintWriter(socket.getOutputStream(), true);

            // Receive username
            username = in.readLine();

            if (username == null || username.isBlank()) {
                return;
            }

            // Register user
            if (server.users.putIfAbsent(username, out) != null) {
                out.println("Username already taken");
                return;
            }

            System.out.println(username + " connected");

            String msg;

            while ((msg = in.readLine()) != null) {

                // Display available users
                if (msg.equals("/list")) {

                    for (String name : server.users.keySet()) {

                        if (!name.equals(username)) {
                            out.println(name);
                        }
                    }
                }

                // Select receiver
                else if (msg.startsWith("/chat ")) {

                    String name = msg.substring(6).trim();

                    receiver = null;

                    if (name.equals(username)) {
                        out.println("Cannot chat with yourself");
                    }

                    else if (server.users.containsKey(name)) {
                        receiver = name;
                        out.println("Chatting with " + receiver);
                    }

                    else {
                        out.println("User unavailable");
                    }
                }

                // Disconnect
                else if (msg.equals("/exit")) {
                    break;
                }

                // Forward message
                else {

                    if (receiver == null) {
                        out.println("Select a user first");
                        continue;
                    }

                    PrintWriter target =
                        server.users.get(receiver);

                    if (target != null) {
                        target.println(username + ": " + msg);
                    }

                    else {
                        out.println("User offline");
                        receiver = null;
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Connection error");
        }

        finally {

            if (username != null && out != null) {
                server.users.remove(username, out);
            }

            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }
}