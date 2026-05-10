package org.example.jpaex.Service;

import lombok.RequiredArgsConstructor;
import org.example.jpaex.Model.Merchant;
import org.example.jpaex.Repository.MerchantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MerchantService {
private final MerchantRepository merchantRepository;

    public List<Merchant> getMerchants() {
        return merchantRepository.findAll();
    }
    public void addMerchant(Merchant merchant){
        merchantRepository.save(merchant);
    }
    public Boolean updateMerchant(Integer id ,Merchant merchant){
        Merchant merchant1= getById(id);
        if (merchant1==null)return false;
        merchant1.setName(merchant.getName());
    merchantRepository.save(merchant1);
    return true;
    }
    public Boolean deleteMerchant(Integer id){
        Merchant merchant1= getById(id);
        if (merchant1==null)return false;
        merchantRepository.delete(merchant1);
        return true;
    }

    public boolean checkMerchantId(Integer merchantId) {
        return getById(merchantId) != null;
    }

    private Merchant getById(Integer id) {
        for (Merchant x : merchantRepository.findAll()) {
            if (Objects.equals(x.getId(), id)) {
                return x;
            }
        }
        return null;
    }
}
