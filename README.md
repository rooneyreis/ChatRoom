This is a simple chat system I made with a server and a client with a graphical interface. The server can handle multiple clients at once, and all connected users can see each other's messages.

The project consists of three main files:

The "Server.java" file is the main server. It runs on port 1234 and waits for clients to connect. Each time a new client connects, it creates a separate handler for them.

The "ClientHandler.java" is responsible for managing each individual client connection. When a client sends a message, this class broadcasts it to every other connected user so everyone in the chat can see it.

The "ClienteChat.java" is the client application with a graphical window. Users enter a username, the server's IP address (like "localhost"), and the port number to connect. Once connected, they can type and send messages which will appear on their screen and be sent to all other users.

To use it, first compile and run the server, then compile and run the client application. You can run multiple client windows to simulate different users chatting together. The server must be started first, and then any number of clients can join the same chat room.

If you want to connect two laptops then:
1. On the laptop that will run the server, find its local IP address.
2. Run Server.java on the first laptop (the server).
3. On the second laptop, run ClienteChat.java and when connecting, instead of "localhost", enter the server laptop's IP address (like 192.168.1.5). Use the same port 1234.