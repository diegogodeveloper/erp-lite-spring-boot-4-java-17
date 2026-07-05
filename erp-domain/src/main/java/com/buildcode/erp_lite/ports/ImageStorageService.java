package com.buildcode.erp_lite.ports;

import com.buildcode.erp_lite.product.ProductImage;

public interface ImageStorageService {
    ProductImage upload(String imageName, byte[] imageData);
    void delete(ProductImage image);
    byte[] download(ProductImage image);
}
