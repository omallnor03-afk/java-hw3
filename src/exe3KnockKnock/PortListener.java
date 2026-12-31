package exe3KnockKnock;
import java.net.*;
import java.io.*;

// Listens to one port and starts a new thread for every client that connects.
public class PortListener implements Runnable {
	private ServerSocket serverSocket;
	private ClientList clients;

	public PortListener(ServerSocket serverSocket, ClientList clients) {
		this.serverSocket = serverSocket;
		this.clients = clients;
	}

	public void run() {
		int clientNumber = 0;
		while (true) {
			try {
				Socket clientSocket = serverSocket.accept();
				clientNumber++;
				Protocol protocol = createProtocol(serverSocket.getLocalPort());
				String name = "port " + serverSocket.getLocalPort() + ", client " + clientNumber;
				new Thread(new ClientHandler(clientSocket, protocol, name)).start();
			} catch (IOException e) {
				System.err.println("Accept failed.");
			}
		}
	}

	// The port decides the protocol. Every client gets a new protocol object,
	// because the object keeps the state of one conversation.
	private Protocol createProtocol(int port) {
		if (port == KnockKnockServer.RUPPIN_PORT)
			return new RuppinRegistrationProtocol(clients);
		return new KnockKnockProtocol();
	}
}
