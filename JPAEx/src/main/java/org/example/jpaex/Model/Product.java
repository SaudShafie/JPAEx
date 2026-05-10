package org.example.jpaex.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(columnDefinition = "varchar(30) not null")
    @NotEmpty
    @Size(min = 3,message = "The name of the Product should be more than three character")
    private String name;
    @Column(columnDefinition = "double not null",check = @CheckConstraint(constraint = "price>0"))
    @Positive
    private double price;
    @Column(columnDefinition = "int not null")
    @NotNull
    private Integer categoryId;
    @Column(columnDefinition = "double not null",check = @CheckConstraint(constraint = "cost_price>0"))

    @Positive
    private double costPrice;
}
