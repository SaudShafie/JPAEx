package org.example.jpaex.Controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.jpaex.ApiResponse.ApiResponse;
import org.example.jpaex.Model.Merchant;

import org.example.jpaex.Service.MerchantService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/merchant")
@RequiredArgsConstructor
public class MerchantController {
    private final MerchantService merchantService;

    @GetMapping("/get-merchants")
    public ResponseEntity<?> getMerchant(){
        ArrayList<Merchant> merchants= (ArrayList<Merchant>) merchantService.getMerchants();
        if (merchants.isEmpty()){
            return ResponseEntity.status(200).body(new ApiResponse("There is no Merchants"));
        }
        return ResponseEntity.status(200).body(merchants);
    }
    @PostMapping("/add-merchant")
    public ResponseEntity<?> addMerchant(@RequestBody @Valid Merchant merchant, Errors errors){
        if (errors.hasErrors()){
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        merchantService.addMerchant(merchant);
            return ResponseEntity.status(200).body(new ApiResponse("New merchant has been added"));


    }
    @PutMapping("/update-merchant/{id}")
    public ResponseEntity<?> updateMerchant(@PathVariable Integer id,@RequestBody @Valid Merchant merchant, Errors errors){
        if (errors.hasErrors()){
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        if (merchantService.updateMerchant(id,merchant)){
            return ResponseEntity.status(200).body(new ApiResponse("merchant has been updated"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("merchant id not found!"));
    }
    @DeleteMapping("/delete-merchant/{id}")
    public ResponseEntity<?> deleteMerchant(@PathVariable Integer id){
        if (merchantService.deleteMerchant(id)){
            return ResponseEntity.status(200).body(new ApiResponse("merchant has been deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("merchant id not found!"));
    }
}
