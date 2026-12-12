package com.deshkar.controller;

import com.deshkar.dto.ProductRequest;
import com.deshkar.dto.ProductResponse;
import com.deshkar.model.Products;
import com.deshkar.service.ProductService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Slf4j
//@RestController
@Controller
@AllArgsConstructor
//@RequestMapping("/api/products")
@RequestMapping("/app/products")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public String getAll(Model model){

        model.addAttribute("products", productService.getActiveProducts());
        return "product/products";
//        return productService.getActiveProducts();
    }

    @GetMapping("/new")
    public String newProduct(Model model) {
        model.addAttribute("product", new ProductRequest());
        return "product/product-new";
    }

    @PostMapping("/add")
    public String addProduct(@ModelAttribute ProductRequest product, RedirectAttributes redirectAttributes){
        log.info(product.toString());
        try {
            productService.saveProduct(product);
            log.info("Product added successfully: " + product.getProductName());
            redirectAttributes.addFlashAttribute("successMessage", "Product added successfully");
            return "redirect:/app/products";
        } catch (Exception e) {
            log.error("Error occurred while adding product: " + product.getProductName(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to add product");
            return "redirect:/app/products/new";
        }

    }

    @PostMapping("/add-all")
    public Products addAll(@RequestBody List<ProductRequest> requests){
//        log.info(product.toString());
         productService.addAll(requests);
         return null;
    }

    @GetMapping("/{id}/edit")
    public String editProduct(@PathVariable long id, Model model) {
        Products product = productService.getById(id);
        model.addAttribute("product", product);
        return "product/product-edit";
    }

    @PostMapping("/{id}/edit")
    public String updateById(@PathVariable long id, @ModelAttribute Products product, RedirectAttributes redirectAttributes){
        log.info("Updating product with ID: " + id);
        productService.updateProductById(id, product);
        redirectAttributes.addFlashAttribute("successMessage", "Product updated successfully");
        return "redirect:/app/products";
    }

    @PostMapping("/{id}/delete")
    public String deleteById(@PathVariable long id, RedirectAttributes redirectAttributes){
        log.info("Deleting product with ID: " + id);
        productService.deleteProductById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Product deleted successfully");
        return "redirect:/app/products";
    }
}
