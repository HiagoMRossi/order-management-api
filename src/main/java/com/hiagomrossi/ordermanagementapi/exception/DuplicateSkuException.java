package com.hiagomrossi.ordermanagementapi.exception;

public class DuplicateSkuException extends RuntimeException {

    public DuplicateSkuException(String sku) {
        super("SKU already registered: " + sku);
    }
}
