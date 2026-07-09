package com.example.perfumeshop.service;

import com.example.perfumeshop.entity.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class AiChatService {

    private final ProductService productService;

    public AiChatService(ProductService productService) {
        this.productService = productService;
    }

    public String chat(String userMessage) {

        String msg = userMessage.toLowerCase(Locale.ROOT);

        // ================== 1️⃣ PHÂN TÍCH Ý ĐỊNH ==================
        String tmpGender = null;
        if (msg.contains("nam")) {
            tmpGender = "nam";
        } else if (msg.contains("nữ") || msg.contains("nu")) {
            tmpGender = "nữ";
        } else if (msg.contains("unisex")) {
            tmpGender = "unisex";
        }

        String tmpScent = null;
        if (msg.contains("gỗ")) {
            tmpScent = "gỗ";
        } else if (msg.contains("ngọt")) {
            tmpScent = "ngọt";
        } else if (msg.contains("tươi") || msg.contains("fresh")) {
            tmpScent = "tươi";
        } else if (msg.contains("trái cây")) {
            tmpScent = "trái cây";
        }

        BigDecimal maxPrice = extractPrice(msg);

        // 👉 BIẾN FINAL ĐỂ TRUYỀN VÀO SERVICE
        final String gender = tmpGender;
        final String scent = tmpScent;

        // ================== 2️⃣ TÌM SẢN PHẨM ==================
        List<Product> products = productService.search(gender, scent, maxPrice);

        // ================== 3️⃣ KHÔNG CÓ KẾT QUẢ ==================
        if (products.isEmpty()) {
            return """
                😥 Mình chưa tìm được sản phẩm phù hợp.
                👉 Bạn thử cung cấp thêm:
                • Nam / Nữ / Unisex
                • Mùi hương (gỗ, ngọt, tươi, trái cây…)
                • Tầm giá (1 – 3 triệu)
                """;
        }

        // ================== 4️⃣ TRẢ LỜI KIỂU SHOPEE ==================
        StringBuilder reply = new StringBuilder(
                "✨ Mình gợi ý cho bạn những sản phẩm phù hợp:\n\n"
        );

        products.stream().limit(3).forEach(p -> {
            reply.append("🌸 ").append(p.getTenSanPham()).append("\n");

            if (p.getThuonghieu() != null) {
                reply.append("🏷 Thương hiệu: ")
                     .append(p.getThuonghieu().getTenthuonghieu())
                     .append("\n");
            }

            reply.append("💰 Giá: ")
                 .append(formatPrice(p.getGiaBan()))
                 .append(" VNĐ\n\n");
        });

        reply.append("👉 Bạn thích mùi **nhẹ hay đậm** để mình tư vấn kỹ hơn nhé 😊");

        return reply.toString();
    }

    // ================== HỖ TRỢ ==================

    private BigDecimal extractPrice(String msg) {
        if (msg.contains("1 triệu")) return new BigDecimal("1000000");
        if (msg.contains("2 triệu")) return new BigDecimal("2000000");
        if (msg.contains("3 triệu")) return new BigDecimal("3000000");
        if (msg.contains("dưới 5 triệu")) return new BigDecimal("5000000");
        return null;
    }

    private String formatPrice(BigDecimal price) {
        if (price == null) return "Liên hệ";
        return price.toPlainString();
    }
}