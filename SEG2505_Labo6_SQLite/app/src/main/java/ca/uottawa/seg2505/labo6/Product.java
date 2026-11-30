package ca.uottawa.seg2505.labo6;

/** Données d'un produit ; productID correspond à la clé SQLite _id. */
public final class Product {
    private final long productID;
    private final String name;
    private final int sku;

    public Product(long productID, String name, int sku) {
        this.productID = productID;
        this.name = name;
        this.sku = sku;
    }

    public long getProductID() { return productID; }
    public String getName() { return name; }
    public int getSKU() { return sku; }
}
