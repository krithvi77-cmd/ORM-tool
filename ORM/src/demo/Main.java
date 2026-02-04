package demo;

import java.sql.Connection;
import java.sql.DriverManager;

import orm.OrmTemplate;

public class Main {
    public static void main(String[] args) {
        String dbUrl = "jdbc";
        
        try (Connection conn = DriverManager.getConnection(dbUrl, "sai", "password")) {
            
            conn.createStatement().execute("CREATE TABLE users (user_id INT PRIMARY KEY, name VARCHAR(255), email VARCHAR(255))");

            OrmTemplate<User, Integer> orm = new OrmTemplate<>(conn);

            User u1 = new User(1, "sai", "sai@gmail.com");
            orm.save(u1);
            System.out.println("Saved: " + u1);

            User retrieved = orm.findById(User.class, 1);
            System.out.println("Retrieved: " + retrieved);

            orm.deleteById(User.class, 1);
            System.out.println("Deleted User 1");

            User check = orm.findById(User.class, 1);
            System.out.println("Check if exists: " + check);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
