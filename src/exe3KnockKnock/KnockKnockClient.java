package exe3KnockKnock;
import java.io.*;
import java.net.*;

public class KnockKnockClient {
	public static void main(String[] args) throws IOException {

		Socket kkSocket = null;
		PrintWriter out = null;
		BufferedReader in = null;
		BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));

		System.out.println("Enter port (4444 = Knock Knock, 4445 = Registration):");
		int port = Integer.parseInt(stdIn.readLine());

		try {
			kkSocket = new Socket("127.0.0.1", port);
			out = new PrintWriter(kkSocket.getOutputStream(), true);
			in = new BufferedReader(new InputStreamReader(kkSocket.getInputStream()));
		} catch (UnknownHostException e) {
			System.err.println("Don't know about host: your host.");
			System.exit(1);
		} catch (IOException e) {
			System.err.println("Couldn't get I/O for the connection to: your host.");
			System.exit(1);
		}

		String fromServer;
		String fromUser;

		while ((fromServer = in.readLine()) != null) {
			System.out.println("Server: " + fromServer);
			if (isLastMessage(fromServer))
				break;

			fromUser = stdIn.readLine();
			if (fromUser != null) {
				System.out.println("Client: " + fromUser);
				out.println(fromUser);
			}
		}

		out.close();
		in.close();
		stdIn.close();
		kkSocket.close();
	}

	private static boolean isLastMessage(String line) {
		return line.equals("Bye.")
				|| line.equals("Goodbye.")
				|| line.equals("Registration complete.")
				|| line.endsWith("Your information has been updated.");
	}
}