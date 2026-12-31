package exe3KnockKnock;
import java.io.*;
import java.net.*;

public class PortListener implements Runnable {
	private int port;
	private ClientList clients;

	public PortListener(int port, ClientList clients) {
		this.port = port;
		this.clients = clients;
	}

	@Override
	public void run() {
		ServerSocket serverSocket = null;
		try {
			serverSocket = new ServerSocket(port);
		} catch (IOException e) {
			System.err.println("Could not listen on port: " + port);
			System.exit(1);
		}
		System.out.println("Listening on port " + port);

		while (true) {
			try {
				Socket clientSocket = serverSocket.accept();
				System.out.println("New client connected on port " + port);
				Thread t = new Thread(new ClientHandler(clientSocket, clients, port));
				t.start();
			} catch (IOException e) {
				System.err.println("Accept failed.");
			}
		}
	}
}