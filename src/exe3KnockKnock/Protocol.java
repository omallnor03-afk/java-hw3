package exe3KnockKnock;

// A conversation between the server and one client.
// ClientHandler works with this interface, so it can run any protocol.
public interface Protocol {

	// Gets the client's line (null at the beginning) and returns the server's answer.
	String processInput(String theInput);

	// true when the conversation is over and the server should disconnect.
	boolean isFinished();
}
