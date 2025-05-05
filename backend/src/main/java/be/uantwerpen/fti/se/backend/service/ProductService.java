package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.Tag;
import be.uantwerpen.fti.se.backend.repository.BatchRepository;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private ImageService imageService;

    @Autowired
    private BatchService batchService;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with ID: " + id));
    }

    public Product createProduct(Product product, MultipartFile imageFile) throws IOException {
        resolveTags(product);
        if (imageFile != null && !imageFile.isEmpty())
        {
            ImageData image = imageService.uploadImage(imageFile);
            product.setImage(image);
        }
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product newProduct, MultipartFile imageFile) throws IOException {
        Product existingProduct = getProductById(id);
        if(existingProduct.isThirdParty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with ID: " + id);
        existingProduct.setName(newProduct.getName());
        existingProduct.setDescription(newProduct.getDescription());

        if (newProduct.getTags() != null) {
            resolveTags(newProduct);
            existingProduct.setTags(newProduct.getTags());
        }

        if (imageFile != null && !imageFile.isEmpty())
        {
            ImageData oldImage = null;
            if (existingProduct.getImage() != null) oldImage = existingProduct.getImage();

            ImageData image = imageService.uploadImage(imageFile);
            existingProduct.setImage(image);

            if (oldImage != null) imageService.deleteImage(oldImage);
        }

        return productRepository.save(existingProduct);
    }

    public boolean deleteProduct(Long id) {
        try {
            Product existingProduct = getProductById(id);
            productRepository.delete(existingProduct);
            return true;
        }catch (Exception e) {
            return false;
        }
    }

    public double getCurrentPrice(Long productId) {
        Product product = getProductById(productId);
        if(product.isThirdParty())
            return product.getPrice();
        List<Batch> batches = batchRepository.findByProductIdAndQuantityGreaterThanOrderByPurchaseDateAsc(productId, 0);
        return batches.isEmpty() ? 0.0 : batches.get(0).getPurchasePrice();
    }

    public double processPurchase(Long productId, int quantity) {
        Product product = getProductById(productId);
        if(product.isThirdParty()){
            return product.getPrice()*quantity;
        }
        List<Batch> batches = batchRepository.findByProductIdAndQuantityGreaterThanOrderByPurchaseDateAsc(productId, 0);
        int remaining = quantity;
        double totalPrice = 0.0;
        String productName = product.getName();
        Long batchId;
        int newQuantity;
        for (Batch batch : batches) {
            int used = Math.min(remaining, batch.getQuantity());
            batchId = batch.getId();
            newQuantity = batch.getQuantity() - used;
            totalPrice += used * batch.getPurchasePrice();
            batch.setQuantity(newQuantity);
            // Log the stock change
            System.out.println("Generating stock log ...");
            batchService.generateStockLog(
                    productId,
                    batchId,
                    productName,
                    -used,
                    newQuantity
            );
            remaining -= used;
            if (remaining == 0) break;
        }
        if (remaining > 0) {
            throw new IllegalArgumentException("Not enough stock available. Requested: " + quantity + ", Available: " + (quantity - remaining));
        }
        batchRepository.saveAll(batches);
        return totalPrice;
    }

    public double getPrice(Long productId, int quantity) {
        Product product = getProductById(productId);
        if(product.isThirdParty()){
            return product.getPrice()*quantity;
        }

        List<Batch> batches = batchRepository.findByProductIdAndQuantityGreaterThanOrderByPurchaseDateAsc(productId, 0);
        int remaining = quantity;
        double totalPrice = 0.0;
        Long batchId;
        String productName = product.getName();
        int newQuantity;
        for (Batch batch : batches) {
            int used = Math.min(remaining, batch.getQuantity());
            batchId = batch.getId();
            newQuantity = batch.getQuantity() - used;
            totalPrice += used * batch.getPurchasePrice();
            batch.setQuantity(newQuantity);
            // Log the stock change
            System.out.println("Generating stock log ...");
            batchService.generateStockLog(
                    productId,
                    batchId,
                    productName,
                    -used,
                    newQuantity
            );
            remaining -= used;
            if (remaining == 0) break;
        }
        if (remaining > 0) {
            throw new IllegalArgumentException("Not enough stock available. Requested: " + quantity + ", Available: " + (quantity - remaining));
        }
        return totalPrice;
    }

    private void resolveTags(Product product) {
        if (product.getTags() != null) {
            Set<Tag> resolvedTags = new HashSet<>();
            for (Tag tag : product.getTags()) {
                Tag realTag = tagRepository.findById(tag.getId())
                        .orElseThrow(() -> new IllegalArgumentException("Invalid tag ID: " + tag.getId()));
                resolvedTags.add(realTag);
            }
            product.setTags(resolvedTags);
        }
        else{
            product.setTags(new HashSet<Tag>());
        }
    }

    public void deleteEmptyBatches(Long productId) {
        List<Batch> batches = batchRepository.findByProductId(productId);
        List<Batch> emptyBatches = batches.stream()
                .filter(batch -> batch.getQuantity() <= 0)
                .toList();
        batchRepository.deleteAll(emptyBatches);
    }
}