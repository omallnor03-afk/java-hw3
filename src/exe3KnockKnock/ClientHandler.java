package exe3KnockKnock;
import java.net.*;
import java.io.*;

// Runs the conversation with one client, in its own thread.
public class ClientHandler implements Runnable {
	private Socket clientSocket;
	private Protocol protocol;
	private String name; // only for the server's console

	public ClientHandler(Socket clientSocket, Protocol protocol, String name) {
		this.clientSocket = clientSocket;
		this.protocol = protocol;
		this.name = name;
	}

	public void run() {
		System.out.println("[" + name + "] connected");

		// try-with-resources closes in, out and the socket when the block ends
		try (Socket socket = clientSocket;
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

			send(out, protocol.processInput(null));

			String inputLine;
			while (!protocol.isFinished() && (inputLine = in.readLine()) != null) {
				System.out.println("[" + name + "] Client: " + inputLine);
				send(out, protocol.processInput(inputLine));
			}
		} catch (IOException e) {
			System.err.println("[" + name + "] connection lost");
		}
		System.out.println("[" + name + "] disconnected");
	}

	private void send(PrintWriter out, String text) {
		if (text == null)
			return;
		out.println(text);
		String prefix = "[" + name + "] Server: ";
		System.out.println(prefix + text.trim().replace("\n", "\n" + prefix));
	}
}
