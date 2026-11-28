package com.klef.ms.dto;

public class ProductResponse {
    private Long id;
    private String name;
    private String category;
    private Double price;
    private Integer quantity;
    private String fileUrl;

    public ProductResponse() {}

    public ProductResponse(Long id, String name, String category, Double price, Integer quantity, String fileUrl) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.fileUrl = fileUrl;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String name;
        private String category;
        private Double price;
        private Integer quantity;
        private String fileUrl;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder price(Double price) { this.price = price; return this; }
        public Builder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public Builder fileUrl(String fileUrl) { this.fileUrl = fileUrl; return this; }

        public ProductResponse build() {
            return new ProductResponse(id, name, category, price, quantity, fileUrl);
        }
    }
}
