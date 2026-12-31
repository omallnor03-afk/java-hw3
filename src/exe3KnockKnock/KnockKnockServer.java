package exe3KnockKnock;
import java.net.*;
import java.io.*;

public class KnockKnockServer {
	public static final int KNOCK_PORT = 4444;
	public static final int RUPPIN_PORT = 4445;

	public static void main(String[] args) {
		// One list for all the clients. It lives as long as the server runs.
		ClientList clients = new ClientList();

		ServerSocket knockSocket = openPort(KNOCK_PORT);
		ServerSocket ruppinSocket = openPort(RUPPIN_PORT);

		// accept() blocks, so every port gets its own listening thread.
		new Thread(new PortListener(knockSocket, clients)).start();
		new Thread(new PortListener(ruppinSocket, clients)).start();

		System.out.println("Server is listening on ports " + KNOCK_PORT + " and " + RUPPIN_PORT);
	}

	private static ServerSocket openPort(int port) {
		ServerSocket serverSocket = null;
		try {
			serverSocket = new ServerSocket(port);
		} catch (IOException e) {
			System.err.println("Could not listen on port: " + port + ".");
			System.exit(1);
		}
		return serverSocket;
	}
}
