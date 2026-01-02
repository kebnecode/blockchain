package com.agricultural.blockchain.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProductsViewController {

    @GetMapping("/products")
    public String products() {
        return "products";
    }
}