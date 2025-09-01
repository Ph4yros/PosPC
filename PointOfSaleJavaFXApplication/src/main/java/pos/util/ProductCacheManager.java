package pos.util;

import pos.dao.ProductDAO;
import pos.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProductCacheManager {

    private static ProductCacheManager instance;

    private List<Product> cachedProducts = new ArrayList<>();

    private ProductDAO productDAO = new ProductDAO();

    // Singleton pattern
    private ProductCacheManager() {
        loadProductsFromDB();
    }

    public static synchronized ProductCacheManager getInstance() {
        if (instance == null) {
            instance = new ProductCacheManager();
        }
        return instance;
    }

    public void loadProductsFromDB() {
        cachedProducts = productDAO.getAllProducts();
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(cachedProducts);
    }

    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return getAllProducts();
        }
        String lowerKeyword = keyword.toLowerCase();

        return cachedProducts.stream()
                .filter(p -> p.getName().toLowerCase().contains(lowerKeyword)
                        || p.getBarcode().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    public void updateProduct(Product updatedProduct) {
        productDAO.updateProduct(updatedProduct);

        for (int i = 0; i < cachedProducts.size(); i++) {
            if (cachedProducts.get(i).getId() == updatedProduct.getId()) {
                cachedProducts.set(i, updatedProduct);
                break;
            }
        }
    }

    // Gerekirse ürün ekleme ve silme metodları da eklenebilir
}
