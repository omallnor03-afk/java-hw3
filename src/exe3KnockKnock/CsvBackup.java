package exe3KnockKnock;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Saves the clients to a new CSV file.
public class CsvBackup {

	// Called only from ClientList.addClient, which holds the lock of the list.
	public static void save(List<Client> clients) {
		try {
			File file = createNewFile();
			try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
				writer.println("username,password,academicStatus,years");
				for (Client client : clients)
					writer.println(client.toCsv());
			}
			System.out.println("Backup saved: " + file.getAbsolutePath());
		} catch (IOException e) {
			// A failed backup should not stop the registration
			System.err.println("Backup failed: " + e.getMessage());
		}
	}

	// createNewFile returns false if the file exists, so an old backup is never
	// overwritten. In that case we add a number: backup_DATE_2.csv, backup_DATE_3.csv...
	private static File createNewFile() throws IOException {
		String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
		File file = new File("backup_" + date + ".csv");
		int number = 2;
		while (!file.createNewFile()) {
			file = new File("backup_" + date + "_" + number + ".csv");
			number++;
		}
		return file;
	}
}
