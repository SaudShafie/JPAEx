package org.example.jpaex.Service;

import lombok.RequiredArgsConstructor;
import org.example.jpaex.Model.MerchantStock;
import org.example.jpaex.Repository.MerchantStockRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MerchantStockService {
    private final MerchantStockRepository merchantStockRepository;

    public List<MerchantStock> getMerchantStocks() {
        return merchantStockRepository.findAll();
    }
    public void addMerchantStock(MerchantStock merchantStock){
        merchantStockRepository.save(merchantStock);
    }
    public Boolean deleteMerchantStock(Integer id){
        MerchantStock merchantStock=getById(id);
        if (merchantStock==null) return false;
        merchantStockRepository.delete(merchantStock);
        return true;
    }
    public Boolean updateMerchantStock(Integer id,MerchantStock merchantStock){
        MerchantStock merchantStock1 =getById(id);
        if (merchantStock1==null)return false;
        merchantStock1.setMerchantId(merchantStock.getMerchantId());
        merchantStock1.setStock(merchantStock.getStock());
        merchantStock1.setProductId(merchantStock.getProductId());
        merchantStock1.setSoldQuantity(merchantStock.getSoldQuantity());
        merchantStockRepository.save(merchantStock1);
        return true;
    }

    private MerchantStock getById(Integer id) {
        for (MerchantStock x : merchantStockRepository.findAll()) {
            if (Objects.equals(x.getId(), id)) {
                return x;
            }
        }
        return null;
    }

    public Boolean addToStock(Integer productId,Integer merchantId, int amount) {
        List<MerchantStock> merchantStocks=merchantStockRepository.findAll();
        for (MerchantStock x:merchantStocks){
            if (x.getProductId().equals(productId)&&x.getMerchantId().equals(merchantId)){
                x.setStock(x.getStock()+amount);
                merchantStockRepository.save(x);
                return true;
            }
        }
        return false;
    }

    public Integer findBestOfferMerchantId(Integer productId, Integer quantity) {
        if (quantity <= 0){
            return null;
        }
        Integer bestMerchantId = null;

        for (MerchantStock ms : merchantStockRepository.findAll()){
            if (ms.getProductId().equals(productId) && ms.getStock() >= quantity){
                if (bestMerchantId == null || ms.getMerchantId().compareTo(bestMerchantId) < 0){
                    bestMerchantId = ms.getMerchantId();
                }
            }
        }
        return bestMerchantId;
    }

    public void reduceStock(Integer productId, Integer merchantId, Integer quantity) {
        List<MerchantStock> merchantStocks=merchantStockRepository.findAll();
        for (MerchantStock x:merchantStocks){
            if (x.getProductId().equals(productId)&&x.getMerchantId().equals(merchantId)){
                x.setStock(x.getStock()-quantity);
                merchantStockRepository.save(x);
            }
        }
    }

    public void increaseStock(Integer productId, Integer merchantId, int quantity) {
        for (MerchantStock x:merchantStockRepository.findAll()){
            if (x.getProductId().equals(productId)&&x.getMerchantId().equals(merchantId)){
                x.setStock(x.getStock()+quantity);
                merchantStockRepository.save(x);
            }
        }
    }
}
