package exe3KnockKnock;

public class KnockKnockServer {
	public static final int KNOCK_PORT = 4444;
	public static final int REGISTRATION_PORT = 4445;

	public static void main(String[] args) {
		ClientList clients = new ClientList();

		Thread knockThread = new Thread(new PortListener(KNOCK_PORT, clients));
		Thread registrationThread = new Thread(new PortListener(REGISTRATION_PORT, clients));

		knockThread.start();
		registrationThread.start();
	}
}