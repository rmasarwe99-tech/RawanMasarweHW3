package exe3KnockKnock;

public class RuppinRegistrationProtocol {
	private static final int START = 0;
	private static final int ASK_REGISTER = 1;
	// new user
	private static final int NEW_NAME = 2;
	private static final int NEW_PASSWORD = 3;
	private static final int NEW_STATUS = 4;
	private static final int NEW_YEARS = 5;
	// existing user
	private static final int LOGIN_NAME = 6;
	private static final int LOGIN_PASSWORD = 7;
	private static final int ASK_UPDATE = 8;
	// updating information
	private static final int ASK_CHANGE_NAME = 9;
	private static final int CHANGE_NAME = 10;
	private static final int ASK_CHANGE_PASSWORD = 11;
	private static final int CHANGE_PASSWORD = 12;
	private static final int ASK_CHANGE_YEARS = 13;
	private static final int CHANGE_YEARS = 14;
	private static final int FINISHED = 15;

	private static final String ASK_PASSWORD_TEXT = "Do you want to change your password? (yes/no)";
	private static final String ASK_YEARS_TEXT = "Do you want to update your years of study? (yes/no)";
	private static final String WEAK_PASSWORD_TEXT = "Password not OK. Use at least 9 characters, with an uppercase letter, a lowercase letter and a digit. Try again:";
	private static final String NAME_EXISTS_TEXT = "Name not OK. Username exists. Choose a different name:";
	private static final String THANKS_TEXT = "Thanks. Your information has been updated.";

	private int state = START;
	private ClientList clients;
	private Client currentClient;
	private String username;
	private String password;
	private String status;

	public RuppinRegistrationProtocol(ClientList clients) {
		this.clients = clients;
	}

	public boolean isFinished() {
		return state == FINISHED;
	}

	public String processInput(String theInput) {
		String theOutput = null;

		if (state == START) {
			theOutput = "Do you want to register? (yes/no)";
			state = ASK_REGISTER;
		}
		else if (state == ASK_REGISTER) {
			if (theInput.equals("yes")) {
				theOutput = "Enter a username:";
				state = NEW_NAME;
			} else {
				theOutput = "Username:";
				state = LOGIN_NAME;
			}
		}
		else if (state == NEW_NAME) {
			if (clients.usernameExists(theInput)) {
				theOutput = NAME_EXISTS_TEXT;
			} else {
				username = theInput;
				theOutput = "Checking name... OK. Enter a strong password:";
				state = NEW_PASSWORD;
			}
		}
		else if (state == NEW_PASSWORD) {
			if (isStrongPassword(theInput)) {
				password = theInput;
				theOutput = "Password accepted. What is your academic status? (student/teacher/other)";
				state = NEW_STATUS;
			} else {
				theOutput = WEAK_PASSWORD_TEXT;
			}
		}
		else if (state == NEW_STATUS) {
			status = theInput;
			theOutput = "How many years have you been at Ruppin?";
			state = NEW_YEARS;
		}
		else if (state == NEW_YEARS) {
			int years = Integer.parseInt(theInput);
			if (clients.addClient(new Client(username, password, status, years))) {
				theOutput = "Registration complete.";
				state = FINISHED;
			} else {
				// someone else took the name during this conversation
				theOutput = NAME_EXISTS_TEXT;
				state = NEW_NAME;
			}
		}
		else if (state == LOGIN_NAME) {
			username = theInput;
			theOutput = "Password:";
			state = LOGIN_PASSWORD;
		}
		else if (state == LOGIN_PASSWORD) {
			currentClient = clients.login(username, theInput);
			if (currentClient == null) {
				theOutput = "Wrong username or password. Do you want to register? (yes/no)";
				state = ASK_REGISTER;
			} else {
				theOutput = "Welcome back, " + currentClient.getUsername() + "."
						+ " Last time you defined yourself as " + currentClient.getStatus()
						+ " for " + currentClient.getYears() + " years."
						+ " Do you want to update your information? (yes/no)";
				state = ASK_UPDATE;
			}
		}
		else if (state == ASK_UPDATE) {
			if (theInput.equals("yes")) {
				theOutput = "Do you want to change your username? (yes/no)";
				state = ASK_CHANGE_NAME;
			} else {
				theOutput = "Goodbye.";
				state = FINISHED;
			}
		}
		else if (state == ASK_CHANGE_NAME) {
			if (theInput.equals("yes")) {
				theOutput = "Enter new username:";
				state = CHANGE_NAME;
			} else {
				theOutput = ASK_PASSWORD_TEXT;
				state = ASK_CHANGE_PASSWORD;
			}
		}
		else if (state == CHANGE_NAME) {
			if (clients.updateUsername(currentClient, theInput)) {
				theOutput = "Username updated successfully. " + ASK_PASSWORD_TEXT;
				state = ASK_CHANGE_PASSWORD;
			} else {
				theOutput = NAME_EXISTS_TEXT;
			}
		}
		else if (state == ASK_CHANGE_PASSWORD) {
			if (theInput.equals("yes")) {
				theOutput = "Enter new password:";
				state = CHANGE_PASSWORD;
			} else {
				theOutput = ASK_YEARS_TEXT;
				state = ASK_CHANGE_YEARS;
			}
		}
		else if (state == CHANGE_PASSWORD) {
			if (isStrongPassword(theInput)) {
				clients.updatePassword(currentClient, theInput);
				theOutput = "Password updated successfully. " + ASK_YEARS_TEXT;
				state = ASK_CHANGE_YEARS;
			} else {
				theOutput = WEAK_PASSWORD_TEXT;
			}
		}
		else if (state == ASK_CHANGE_YEARS) {
			if (theInput.equals("yes")) {
				theOutput = "Enter number of years:";
				state = CHANGE_YEARS;
			} else {
				theOutput = THANKS_TEXT;
				state = FINISHED;
			}
		}
		else if (state == CHANGE_YEARS) {
			clients.updateYears(currentClient, Integer.parseInt(theInput));
			theOutput = "Years of study updated successfully. " + THANKS_TEXT;
			state = FINISHED;
		}
		return theOutput;
	}

	private boolean isStrongPassword(String pass) {
		boolean hasUpper = false;
		boolean hasLower = false;
		boolean hasDigit = false;

		for (int i = 0; i < pass.length(); i++) {
			char c = pass.charAt(i);
			if (c >= 'A' && c <= 'Z')
				hasUpper = true;
			else if (c >= 'a' && c <= 'z')
				hasLower = true;
			else if (c >= '0' && c <= '9')
				hasDigit = true;
		}
		return pass.length() >= 9 && hasUpper && hasLower && hasDigit;
	}
}