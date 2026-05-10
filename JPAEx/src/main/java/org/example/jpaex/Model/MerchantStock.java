package org.example.jpaex.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class MerchantStock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(columnDefinition = "int not null")
    @NotNull
    private Integer productId;
    @Column(columnDefinition = "int not null")
    @NotNull
    private Integer merchantId;
    @Column(columnDefinition = "int not null")
    @NotNull
    @Min(value = 10,message = "Stock should be at least 10 at the start ")
    private Integer stock;
    @Column(columnDefinition = "int not null default 0")
    @NotNull
    @Min(value = 0,message = "sold Quantity mast be 0 at first!")
    @Max(value = 0,message = "sold Quantity mast be 0 at first!")
    private Integer soldQuantity;

}
