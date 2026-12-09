
package QuizMaker;

import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;

public class AccountStorage {

    public static void saveAccount(String email, String password) {
        try {
            FileWriter writer = new FileWriter("accounts.txt", true);

            writer.write(email + "," + password + "\n");

            writer.close();

        } catch (Exception e) {
            System.out.println("Error saving account!");
        }
    }

    public static boolean checkAccount(String email, String password) {
        try {
            File file = new File("accounts.txt");
            Scanner reader = new Scanner(file);

            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] account = line.split(",");

                if (account[0].equals(email)
                        && account[1].equals(password)) {
                    reader.close();
                    return true;
                }
            }

            reader.close();

        } catch (Exception e) {
            return false;
        }

        return false;
    }
}
