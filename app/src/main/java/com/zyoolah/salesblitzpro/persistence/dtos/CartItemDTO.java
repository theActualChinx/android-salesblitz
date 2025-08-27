package com.zyoolah.salesblitzpro.persistence.dtos;

public class CartItemDTO {

    private String lineId;
    private String product;
    private String comment;
    private String total;

    public CartItemDTO(String lineId, String product, String comment, String total) {
        this.lineId = lineId;
        this.product = product;
        this.comment = comment;
        this.total = total;
    }

    public String getLineId() {
        return lineId;
    }

    public String getProduct() {
        return product;
    }

    public String getComment() {
        return comment;
    }

    public String getTotal() {
        return total;
    }
}
