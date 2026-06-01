package termProject;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class UserService {

	private static final Path USERS = Paths.get("users.csv");


	public static void register(String username, String password) throws Exception {
		if (username == null || username.isBlank()) {
			throw new Exception("Username cannot be empty.");
		}
		if (password == null || password.isBlank()) {
			throw new Exception("Password cannot be empty.");
		}
		if (username.contains(",") || password.contains(",")) {
			throw new Exception("Comma is not allowed.");
		}


		if (Files.exists(USERS)) {
			for (String line : Files.readAllLines(USERS)) {
				String[] p = line.split(",");
				if (p[0].equals(username)) {
					throw new Exception("Username already exists.");
				}
			}
		}

		String record = username + "," + password + System.lineSeparator();
		Files.writeString(USERS, record, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
	}


	public static boolean login(String username, String password) throws Exception {
		if (!Files.exists(USERS)) {
			return false;
		}

		List<String> lines = Files.readAllLines(USERS);
		for (String line : lines) {
			String[] p = line.split(",");
			if (p.length == 2 && p[0].equals(username) && p[1].equals(password)) {
				return true;
			}
		}
		return false;
	}
}