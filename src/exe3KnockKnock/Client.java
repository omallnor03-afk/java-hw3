package exe3KnockKnock;

// A registered user.
public class Client {
	private String username;
	private String password;
	private String academicStatus;
	private int years;

	public Client(String username, String password, String academicStatus, int years) {
		this.username = username;
		this.password = password;
		this.academicStatus = academicStatus;
		this.years = years;
	}

	// A client with a name only, for searching in the list with contains
	public Client(String username) {
		this(username, "", "", 0);
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getAcademicStatus() {
		return academicStatus;
	}

	public int getYears() {
		return years;
	}

	public void setYears(int years) {
		this.years = years;
	}

	// Usernames are unique, so two clients are equal if they have the same username.
	@Override
	public boolean equals(Object other) {
		if (this == other)
			return true;
		if (!(other instanceof Client))
			return false;
		return username.equals(((Client) other).username);
	}

	@Override
	public int hashCode() {
		return username.hashCode();
	}

	// One line in the CSV file
	public String toCsv() {
		return username + "," + password + "," + academicStatus + "," + years;
	}
}
