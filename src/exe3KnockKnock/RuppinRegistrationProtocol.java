package exe3KnockKnock;

// Registration and login conversation. Every client has its own object,
// and all the objects share the same ClientList.
public class RuppinRegistrationProtocol implements Protocol {
	private enum State {
		START, ASK_REGISTER,
		// new user
		NEW_NAME, NEW_PASSWORD, NEW_STATUS, NEW_YEARS, NAME_TAKEN,
		// existing user
		LOGIN_NAME, LOGIN_PASSWORD, ASK_UPDATE,
		ASK_CHANGE_NAME, CHANGE_NAME,
		ASK_CHANGE_PASSWORD, CHANGE_PASSWORD,
		ASK_CHANGE_YEARS, CHANGE_YEARS,
		FINISHED
	}

	private static final int MIN_PASSWORD_LENGTH = 9;
	private static final String NAME_EXISTS = "Name not OK. Username exists. Choose a different name:";
	private static final String WEAK_PASSWORD = "Password not OK. Use at least " + MIN_PASSWORD_LENGTH
			+ " characters, with an uppercase letter, a lowercase letter and a digit. Try again:";
	private static final String ASK_PASSWORD_CHANGE = "Do you want to change your password? (yes/no)";
	private static final String ASK_YEARS_CHANGE = "Do you want to update your years of study? (yes/no)";
	private static final String UPDATE_DONE = "Thanks. Your information has been updated.";

	private ClientList clients;
	private State state = State.START;

	// What the user typed until now
	private String username;
	private String password;
	private String academicStatus;
	private int years;

	// The user that logged in
	private Client currentClient;

	public RuppinRegistrationProtocol(ClientList clients) {
		this.clients = clients;
	}

	public boolean isFinished() {
		return state == State.FINISHED;
	}

	// An answer can have a few lines. The "\n" at the end creates an empty line,
	// which tells the client that the server finished and it is the user's turn.
	// After the last message there is no empty line, because the server disconnects.
	public String processInput(String theInput) {
		String theOutput = nextOutput(theInput);
		if (isFinished())
			return theOutput;
		return theOutput + "\n";
	}

	private String nextOutput(String theInput) {
		switch (state) {
		case START:
			state = State.ASK_REGISTER;
			return "Do you want to register? (yes/no)";

		case ASK_REGISTER:
			if (theInput.equals("yes")) {
				state = State.NEW_NAME;
				return "Enter a username:";
			}
			state = State.LOGIN_NAME;
			return "Username:";

		// ----- new user -----
		case NEW_NAME:
			if (clients.nameExists(theInput))
				return NAME_EXISTS;
			username = theInput;
			state = State.NEW_PASSWORD;
			return "Checking name...\nOK. Enter a strong password:";

		case NEW_PASSWORD:
			if (!isStrongPassword(theInput))
				return WEAK_PASSWORD;
			password = theInput;
			state = State.NEW_STATUS;
			return "Password accepted.\nWhat is your academic status? (student/teacher/other)";

		case NEW_STATUS:
			academicStatus = theInput;
			state = State.NEW_YEARS;
			return "How many years have you been at Ruppin?";

		case NEW_YEARS:
			years = Integer.parseInt(theInput);
			return register();

		case NAME_TAKEN:
			username = theInput;
			return register();

		// ----- existing user -----
		case LOGIN_NAME:
			username = theInput;
			state = State.LOGIN_PASSWORD;
			return "Password:";

		case LOGIN_PASSWORD:
			currentClient = clients.login(username, theInput);
			if (currentClient == null) {
				state = State.LOGIN_NAME;
				return "Wrong username or password. Try again.\nUsername:";
			}
			state = State.ASK_UPDATE;
			return "Welcome back, " + username + ".\n" + clients.describe(currentClient)
					+ "\nDo you want to update your information? (yes/no)";

		case ASK_UPDATE:
			if (theInput.equals("yes")) {
				state = State.ASK_CHANGE_NAME;
				return "Do you want to change your username? (yes/no)";
			}
			state = State.FINISHED;
			return "Goodbye, " + username + ".";

		case ASK_CHANGE_NAME:
			if (theInput.equals("yes")) {
				state = State.CHANGE_NAME;
				return "Enter new username:";
			}
			state = State.ASK_CHANGE_PASSWORD;
			return ASK_PASSWORD_CHANGE;

		case CHANGE_NAME:
			if (!clients.updateUsername(currentClient, theInput))
				return NAME_EXISTS;
			state = State.ASK_CHANGE_PASSWORD;
			return "Username updated successfully.\n" + ASK_PASSWORD_CHANGE;

		case ASK_CHANGE_PASSWORD:
			if (theInput.equals("yes")) {
				state = State.CHANGE_PASSWORD;
				return "Enter new password:";
			}
			state = State.ASK_CHANGE_YEARS;
			return ASK_YEARS_CHANGE;

		case CHANGE_PASSWORD:
			if (!isStrongPassword(theInput))
				return WEAK_PASSWORD;
			clients.updatePassword(currentClient, theInput);
			state = State.ASK_CHANGE_YEARS;
			return "Password updated successfully.\n" + ASK_YEARS_CHANGE;

		case ASK_CHANGE_YEARS:
			if (theInput.equals("yes")) {
				state = State.CHANGE_YEARS;
				return "Enter number of years:";
			}
			state = State.FINISHED;
			return UPDATE_DONE;

		case CHANGE_YEARS:
			clients.updateYears(currentClient, Integer.parseInt(theInput));
			state = State.FINISHED;
			return "Years of study updated successfully.\n" + UPDATE_DONE;

		default:
			return "";
		}
	}

	// addClient checks the name again. Another client could have registered with
	// the same name while this user was typing the other details.
	private String register() {
		Client client = new Client(username, password, academicStatus, years);
		if (!clients.addClient(client)) {
			state = State.NAME_TAKEN;
			return NAME_EXISTS;
		}
		state = State.FINISHED;
		return "Registration complete.";
	}

	private boolean isStrongPassword(String password) {
		boolean hasUpper = false;
		boolean hasLower = false;
		boolean hasDigit = false;
		for (char c : password.toCharArray()) {
			if (Character.isUpperCase(c))
				hasUpper = true;
			else if (Character.isLowerCase(c))
				hasLower = true;
			else if (Character.isDigit(c))
				hasDigit = true;
		}
		return password.length() >= MIN_PASSWORD_LENGTH && hasUpper && hasLower && hasDigit;
	}
}
