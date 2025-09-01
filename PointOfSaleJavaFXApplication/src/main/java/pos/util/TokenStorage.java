package pos.util;

import java.io.*;

public class TokenStorage {
    private static final String FILE_PATH = "token.txt";

    public static void saveToken(String token) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            writer.write(token);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String loadToken() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            return reader.readLine();
        } catch (IOException e) {
            return null;
        }
    }

    public static void clearToken() {
        new File(FILE_PATH).delete();
    }
}
