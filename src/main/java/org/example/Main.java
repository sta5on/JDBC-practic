import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.*;

public class Main {

    private static final String url = "jdbc:postgresql://localhost:5432/";
    private static final String username = "postgres";
    private static final String password = "password";

    static void checkConnection() {
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            System.out.println("Connection is succesfull!\n");
        } catch (SQLException e) {
            System.err.println("Error: \n" + e);
            e.printStackTrace();
        }
    }

    static void returnAllTable() {
        String sql = """
                Select * from users
                order by id;
                """;
        try (Connection connection = DriverManager.getConnection(url, username, password); PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet result = preparedStatement.executeQuery();
            System.out.println("Data:");
            while (result.next()) {
                int id = result.getInt("id");
                String name = result.getString("name");
                String surname = result.getString("surname");
                int salary = result.getInt("salary");

                System.out.printf("User #%d, Name: %s, Surname: %s, salary: %d\n", id, name, surname, salary);
            }

        } catch (SQLException e) {
            System.err.println("Error: \n" + e);
            e.printStackTrace();
        }
    }

    static void insertUser(String name, String surname, int salary) {
        String sql = """
                insert into users(name, surname, salary)
                values (?, ?, ?)
                """;

        try (Connection connection = DriverManager.getConnection(url, username, password); PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, name);
            preparedStatement.setString(2, surname);
            preparedStatement.setInt(3, salary);

            int res = preparedStatement.executeUpdate();
            System.out.printf("User is added\n");
        } catch (SQLException e) {
            System.out.println("Error: \n" + e);
            e.printStackTrace();
        }
    }

    static void deleteUser(int userId) {
        String sql = """
                delete from users
                where id = (?)
                """;
        try (Connection connection = DriverManager.getConnection(url, username, password); PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);

            int res = preparedStatement.executeUpdate();
            if (res > 0) {
                System.out.printf("\nUser %d is deleted\n", userId);
            }
        } catch (SQLException e) {
            System.out.println("Error: \n" + e);
            e.printStackTrace();
        }
    }

    static void returnUser(int userId) {
        String sql = """
                select *
                from users
                where id = (?)
                """;
        try (Connection connection = DriverManager.getConnection(url, username, password); PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                String surname = resultSet.getString("surname");
                int salary = resultSet.getInt("salary");

                System.out.printf("User #%d, Name: %s, Surname: %s, salary: %d\n", id, name, surname, salary);
            } else {
                System.out.printf("User by id %d, not found\n", userId);
            }
        } catch (SQLException e) {
            System.err.println("Error: \n" + e);
            e.printStackTrace();
        }
    }

    static void updateUser(int userId, String name, String surname, int salary) {
        String sql = """
                update users
                set name = (?), surname = (?), salary = (?)
                where id = (?)
                """;

        try (Connection connection = DriverManager.getConnection(url, username, password); PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, name);
            preparedStatement.setString(2, surname);
            preparedStatement.setInt(3, salary);
            preparedStatement.setInt(4, userId);

            int result = preparedStatement.executeUpdate();
            if (result > 0) {
                System.out.printf("User with id %d, is succesfully updated\n", userId);
            } else {
                System.out.printf("User with id %d, is not found... Check your id\n", userId);
            }
        } catch (SQLException e) {
            System.err.println("Error: \n" + e);
            e.printStackTrace();
        }
    }

    static String inString() {
        String str = "";
        BufferedReader box = new BufferedReader(new InputStreamReader(System.in));

        try {
            str = box.readLine();
        } catch (IOException e) {
        }
        return str;
    }

    static int inInt() {
        return (Integer.valueOf(inString())).intValue();
    }

    static double inDouble() {
        return (Double.valueOf(inString())).doubleValue();
    }

    static float inFloat() {
        return (Float.valueOf(inString())).floatValue();
    }

    static int numInput() {
        int integer;
        while (true) {
            try {
                integer = inInt();
                if (integer > 0) {
                    break;
                } else {
                    System.out.println("This integer must be greather than 0!");
                }
            } catch (Exception e) {
                System.out.println("Your input must be an integer");
            }
        }
        return integer;
    }

    static String textInput() {
        String text;
        while (true) {
            try {
                text = inString();
                break;
            } catch (Exception e) {
                System.out.println("Your name must be an string");
            }
        }
        return text;
    }

    public static void main(String[] args) {
        boolean running = true;
        System.out.println("Welcome to DB application");
        System.out.println("Please select your option");

        while (running) {
            System.out.println("""
                                1 - Check connection to database
                                2 - Print whole table "Users"
                                3 - Print field by id
                                4 - Add new user
                                5 - Update user by id
                                6 - Delete user by id
                                0 - Exit from application  
                                """);
            int userChose;
            try {
                userChose = inInt();

                switch (userChose) {
                    case 1:
                        checkConnection();
                        break;
                    case 2:
                        returnAllTable();
                        break;
                    case 3:
                        System.out.println("Enter your id: ");
                        returnUser(numInput());
                        break;
                    case 4:
                        System.out.println("Enter next fields of your new user");
                        String name;
                        String surname;
                        int salary;
                        System.out.println("Enter your name");
                        name = textInput();
                        System.out.println("Enter your surname");
                        surname = textInput();
                        System.out.println("Enter salary");
                        salary = numInput();
                        insertUser(name, surname, salary);
                        break;
                    case 5:
                        System.out.println("Enter next fields of your new user");
                        System.out.println("Enter user id");
                        int userId = numInput();
                        System.out.println("Check your user now:");
                        returnUser(userId);
                        System.out.println("If you want to change something, enter new values, and repeat old");
                        System.out.println("Enter user`s name");
                        name = textInput();
                        System.out.println("Enter user`s surname");
                        surname = textInput();
                        System.out.println("Enter user`s salary");
                        salary = numInput();
                        updateUser(userId, name, surname, salary);
                        break;
                    case 6:
                        System.out.println("Enter user`s id to delete: ");
                        deleteUser(numInput());
                        break;
                    case 0:
                        System.out.println("Exiting...");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option, try again");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        // если юзер не найден в третьем и еще где то, то делать брейк... при вводе полей имя фамилия подписать перед вводом что мы вводим



//
//        checkConnection();
//        returnAllTable();
////                    preparedStatement.setInt(1, 1);
//        String name = "Ghenadii";
//        String surname = "Bukin";
//        int salary = 100;
//
//        insertUser(name, surname, salary);
//
//        returnAllTable();
//
//        deleteUser(3);
//        deleteUser(4);
//
//        returnAllTable();
//
//        returnUser(4);
//
//        updateUser(10, "sdds", "sdds", 12);
//        returnUser(10);

    }
}
