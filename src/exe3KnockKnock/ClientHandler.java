package exe3KnockKnock;
import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
	private Socket clientSocket;
	private ClientList clients;
	private int port;

	public ClientHandler(Socket clientSocket, ClientList clients, int port) {
		this.clientSocket = clientSocket;
		this.clients = clients;
		this.port = port;
	}

	@Override
	public void run() {
		try {
			PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
			BufferedReader in = new BufferedReader(
					new InputStreamReader(clientSocket.getInputStream()));

			if (port == KnockKnockServer.REGISTRATION_PORT)
				runRegistration(in, out);
			else
				runKnockKnock(in, out);
		} catch (IOException e) {
			System.err.println("Client disconnected: " + e.getMessage());
		} finally {
			try {
				clientSocket.close();
				System.out.println("Client " + clientSocket.getPort() + " disconnected");
			} catch (IOException e) {
				System.err.println("Could not close socket.");
			}
		}
	}

	private void runKnockKnock(BufferedReader in, PrintWriter out) throws IOException {
		String inputLine;
		KnockKnockProtocol kkp = new KnockKnockProtocol();
		send(out, kkp.processInput(null));

		while ((inputLine = in.readLine()) != null) {
			printClientLine(inputLine);
			if (inputLine.equals("q")) break;
			send(out, kkp.processInput(inputLine));
		}
	}

	private void runRegistration(BufferedReader in, PrintWriter out) throws IOException {
		String inputLine;
		RuppinRegistrationProtocol rrp = new RuppinRegistrationProtocol(clients);
		send(out, rrp.processInput(null));

		while (!rrp.isFinished() && (inputLine = in.readLine()) != null) {
			printClientLine(inputLine);
			send(out, rrp.processInput(inputLine));
		}
	}

	private void send(PrintWriter out, String line) {
		System.out.println("[" + clientSocket.getPort() + "] Server: " + line);
		out.println(line);
	}

	private void printClientLine(String line) {
		System.out.println("[" + clientSocket.getPort() + "] Client: " + line);
	}
}