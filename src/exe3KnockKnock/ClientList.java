package exe3KnockKnock;
import java.util.ArrayList;
import java.util.List;

// The shared list of registered users. All the client threads use the same object,
// so every method is synchronized: only one thread at a time can touch the list
// or the Client objects in it.
public class ClientList {
	private static final int BACKUP_EVERY = 3;

	private List<Client> clientState = new ArrayList<>();

	public synchronized boolean nameExists(String username) {
		return clientState.contains(new Client(username));
	}

	// Checks the name and adds the client in one synchronized step.
	// Returns false if the name was already taken.
	public synchronized boolean addClient(Client client) {
		if (clientState.contains(client))
			return false;
		clientState.add(client);
		if (clientState.size() % BACKUP_EVERY == 0)
			CsvBackup.save(clientState);
		return true;
	}

	// Returns the matching client, or null if the username or password is wrong.
	public synchronized Client login(String username, String password) {
		for (Client client : clientState) {
			if (client.getUsername().equals(username) && client.getPassword().equals(password))
				return client;
		}
		return null;
	}

	// Checks the new name and changes it in one synchronized step.
	public synchronized boolean updateUsername(Client client, String newName) {
		if (clientState.contains(new Client(newName)))
			return false;
		client.setUsername(newName);
		return true;
	}

	public synchronized void updatePassword(Client client, String newPassword) {
		client.setPassword(newPassword);
	}

	public synchronized void updateYears(Client client, int years) {
		client.setYears(years);
	}

	public synchronized String describe(Client client) {
		return "Last time you defined yourself as " + client.getAcademicStatus()
				+ " for " + client.getYears() + " years.";
	}
}
