package org.example.jpaex.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(columnDefinition = "varchar(30) not null")
    @NotEmpty
    @Size(min = 5,message = "The username should be more than 5 character")
    private String username;
    @Column(columnDefinition = "varchar(100) not null")
    @NotEmpty
    @Size(min = 6,message = "password should be at least 6 character")
    @Pattern(regexp = "^(?=.*\\d)(?=.*[a-zA-Z])[a-zA-Z\\d]+$",message = "The password should have both digits and characters")
    private String password;
    @Column(columnDefinition = "varchar(100) not null")

    @NotEmpty
    @Email
    private String email;
    @Column(columnDefinition = "varchar(20) not null",check = @CheckConstraint(constraint = "role IN ('Customer' , 'Admin')"))
    @NotEmpty
    @Pattern(regexp = "^(Admin|Customer)$",message = "The role should be ether Admin or Customer")
    private String role;
    @Column(columnDefinition = "double not null",check = @CheckConstraint(constraint = "balance>0"))
    @Positive(message = "the balance should be a positive number")
    private Double balance;
    // [productId, merchantId, quantity]
    @Transient
    private ArrayList<Integer[]> purchases = new ArrayList<>();

    public User( String username, String password, String email, String role, double balance) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.balance = balance;
        this.purchases = new ArrayList<>();
    }

}
