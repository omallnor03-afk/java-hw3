package exe3KnockKnock;
import java.io.*;
import java.net.*;

// Client for the registration protocol (port 4445).
// The server can send a few lines in a row. An empty line means "your turn".
public class RuppinClient {
	public static void main(String[] args) throws IOException {

		Socket socket = null;
		PrintWriter out = null;
		BufferedReader in = null;

		try {
			socket = new Socket("127.0.0.1", 4445);
			out = new PrintWriter(socket.getOutputStream(), true);
			in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
		} catch (IOException e) {
			System.err.println("Couldn't get I/O for the connection to: your host.");
			System.exit(1);
		}

		BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
		String fromServer;
		String fromUser;

		// readLine returns null when the server disconnects
		while ((fromServer = in.readLine()) != null) {
			if (!fromServer.isEmpty()) {
				System.out.println("Server: " + fromServer);
				continue;
			}

			fromUser = stdIn.readLine();
			if (fromUser == null)
				break;
			System.out.println("Client: " + fromUser);
			out.println(fromUser);
		}

		out.close();
		in.close();
		stdIn.close();
		socket.close();
	}
}
