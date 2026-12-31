package exe3KnockKnock;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ClientList {
	private List<Client> clientState = new ArrayList<>();

	public synchronized boolean usernameExists(String username) {
		return clientState.contains(new Client(username, "", "", 0));
	}

	public synchronized boolean addClient(Client client) {
		if (clientState.contains(client))
			return false;
		clientState.add(client);
		if (clientState.size() % 3 == 0)
			saveBackup();
		return true;
	}

	public synchronized Client login(String username, String password) {
		for (Client c : clientState) {
			if (c.getUsername().equals(username) && c.getPassword().equals(password))
				return c;
		}
		return null;
	}

	public synchronized boolean updateUsername(Client client, String newUsername) {
		if (usernameExists(newUsername))
			return false;
		client.setUsername(newUsername);
		return true;
	}

	public synchronized void updatePassword(Client client, String newPassword) {
		client.setPassword(newPassword);
	}

	public synchronized void updateYears(Client client, int newYears) {
		client.setYears(newYears);
	}

	private void saveBackup() {
		DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
		String date = LocalDateTime.now().format(format);

		File file = new File("backup_" + date + ".csv");
		int number = 2;
		while (file.exists()) {
			file = new File("backup_" + date + "_" + number + ".csv");
			number++;
		}

		try {
			PrintWriter writer = new PrintWriter(new FileWriter(file));
			writer.println("username,password,status,years");
			for (Client c : clientState) {
				writer.println(c.getUsername() + "," + c.getPassword() + ","
						+ c.getStatus() + "," + c.getYears());
			}
			writer.close();
			System.out.println("Backup saved: " + file.getName());
		} catch (IOException e) {
			System.err.println("Could not save backup: " + e.getMessage());
		}
	}
}