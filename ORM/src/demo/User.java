package demo;

import orm.annotation.*;

@Entity("users")
public class User {
    
    @Id
    @Column("user_id")
    private Integer id;
    
    @Column
    private String name;
    
    private String email;

    public User() {}

    public User(Integer id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    @Override
    public String toString() {
        return "User [id=" + id + ", name=" + name + ", email=" + email + "]";
    }
}
