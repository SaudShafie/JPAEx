package org.example.jpaex.Controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.jpaex.ApiResponse.ApiResponse;
import org.example.jpaex.Model.MerchantStock;
import org.example.jpaex.Service.MerchantStockService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/merchant-stock")
@RequiredArgsConstructor
public class MerchantStockController {
    private final MerchantStockService merchantStockService;
    @GetMapping("/get-merchants-stocks")
    public ResponseEntity<?> getMerchantStock(){
        ArrayList<MerchantStock> merchantStocks= (ArrayList<MerchantStock>) merchantStockService.getMerchantStocks();
        if (merchantStocks.isEmpty()){
            return ResponseEntity.status(200).body(new ApiResponse("There is no Merchant Stocks"));
        }
        return ResponseEntity.status(200).body(merchantStocks);
    }
    @PostMapping("/add-merchant-stock")
    public ResponseEntity<?> addMerchantStock(@RequestBody @Valid MerchantStock merchantStock, Errors errors){
        if (errors.hasErrors()){
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        merchantStockService.addMerchantStock(merchantStock);
            return ResponseEntity.status(200).body(new ApiResponse("New merchant stock has been added"));
    }
    @PutMapping("/update-merchant-stock/{id}")
    public ResponseEntity<?> updateMerchantStock(@PathVariable Integer id,@RequestBody @Valid MerchantStock merchantStock, Errors errors){
        if (errors.hasErrors()){
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        if (merchantStockService.updateMerchantStock(id,merchantStock)){
            return ResponseEntity.status(200).body(new ApiResponse("merchant stock has been updated"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("merchant stock id not found!"));
    }
    @DeleteMapping("/delete-merchant-stock/{id}")
    public ResponseEntity<?> deleteMerchantStock(@PathVariable Integer id){
        if (merchantStockService.deleteMerchantStock(id)){
            return ResponseEntity.status(200).body(new ApiResponse("merchant stock has been deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("merchant stock id not found!"));
    }
    @PutMapping("/add-to-stock/{productId}/{merchantId}/{amount}")
    public ResponseEntity<?> addToStock(@PathVariable Integer productId,@PathVariable Integer merchantId ,@PathVariable int amount){
        if (amount<=0){
            return  ResponseEntity.status(400).body(new ApiResponse("You can not add 0 or less to the stock"));
        }
        if (merchantStockService.addToStock(productId,merchantId,amount)){
            return ResponseEntity.status(200).body(new ApiResponse("The stock has been updated"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("merchant stock id not found!"));
    }
}
