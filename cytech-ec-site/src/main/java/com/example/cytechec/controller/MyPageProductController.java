package com.example.cytechec.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.cytechec.dto.ProductManageForm;
import com.example.cytechec.entity.Product;
import com.example.cytechec.entity.User;
import com.example.cytechec.service.ProductService;
import com.example.cytechec.service.UserService;

@Controller
public class MyPageProductController {

    private static final String DEFAULT_IMAGE_PATH = "/img/no-image.svg";
    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("jpg", "jpeg", "png", "gif", "webp", "svg");

    private final ProductService productService;
    private final UserService userService;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    public MyPageProductController(ProductService productService, UserService userService) {
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping("/mypage/products")
    public String list(Model model, Principal principal) {
        User loginUser = userService.findByEmail(principal.getName());
        model.addAttribute("productList", productService.findByUserId(loginUser.getId()));
        return "mypage/product-list";
    }

    @GetMapping("/mypage/products/new")
    public String createForm(Model model) {
        ProductManageForm productForm = new ProductManageForm();
        productForm.setIncludeTax(1);
        productForm.setCurrentImgPath(DEFAULT_IMAGE_PATH);
        setFormCommonAttributes(model, productForm, true, null);
        return "mypage/product-form";
    }

    @PostMapping("/mypage/products")
    public String create(@Valid @ModelAttribute("productForm") ProductManageForm productForm,
                         BindingResult bindingResult,
                         Model model,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {

        prepareImagePath(productForm, bindingResult);

        if (bindingResult.hasErrors()) {
            setFormCommonAttributes(model, productForm, true, null);
            return "mypage/product-form";
        }

        User loginUser = userService.findByEmail(principal.getName());
        productService.createByUser(loginUser.getId(), productForm);
        redirectAttributes.addFlashAttribute("successMessage", "商品を登録しました。");
        return "redirect:/mypage/products";
    }

    @GetMapping("/mypage/products/{id}/edit")
    public String editForm(@PathVariable Integer id,
                           Model model,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {

        User loginUser = userService.findByEmail(principal.getName());
        Product product = productService.findByIdAndUserId(id, loginUser.getId());

        if (product == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "対象の商品が見つからないか、編集権限がありません。");
            return "redirect:/mypage/products";
        }

        ProductManageForm productForm = productService.toManageForm(product);
        if (productForm.getCurrentImgPath() == null || productForm.getCurrentImgPath().isBlank()) {
            productForm.setCurrentImgPath(DEFAULT_IMAGE_PATH);
        }

        setFormCommonAttributes(model, productForm, false, id);
        return "mypage/product-form";
    }

    @PostMapping("/mypage/products/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("productForm") ProductManageForm productForm,
                         BindingResult bindingResult,
                         Model model,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {

        prepareImagePath(productForm, bindingResult);

        if (bindingResult.hasErrors()) {
            setFormCommonAttributes(model, productForm, false, id);
            return "mypage/product-form";
        }

        User loginUser = userService.findByEmail(principal.getName());
        Product updated = productService.updateByUser(id, loginUser.getId(), productForm);

        if (updated == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "対象の商品が見つからないか、編集権限がありません。");
            return "redirect:/mypage/products";
        }

        redirectAttributes.addFlashAttribute("successMessage", "商品を更新しました。");
        return "redirect:/mypage/products";
    }

    @PostMapping("/mypage/products/{id}/delete")
    public String delete(@PathVariable Integer id,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {

        User loginUser = userService.findByEmail(principal.getName());
        boolean deleted = productService.deleteByUser(id, loginUser.getId());

        if (!deleted) {
            redirectAttributes.addFlashAttribute("errorMessage", "対象の商品が見つからないか、削除権限がありません。");
            return "redirect:/mypage/products";
        }

        redirectAttributes.addFlashAttribute("successMessage", "商品を削除しました。");
        return "redirect:/mypage/products";
    }

    private void setFormCommonAttributes(Model model,
                                         ProductManageForm productForm,
                                         boolean isNew,
                                         Integer productId) {
        model.addAttribute("productForm", productForm);
        model.addAttribute("companyList", productService.findAllCompanies());
        model.addAttribute("categoryList", productService.findAllCategories());
        model.addAttribute("isNew", isNew);
        model.addAttribute("productId", productId);
        model.addAttribute("formAction", isNew ? "/mypage/products" : "/mypage/products/" + productId);
    }

    private void prepareImagePath(ProductManageForm productForm, BindingResult bindingResult) {
        MultipartFile imageFile = productForm.getImageFile();

        if (imageFile != null && !imageFile.isEmpty()) {
            String originalFilename = imageFile.getOriginalFilename();
            String extension = getExtension(originalFilename);

            if (extension == null || !ALLOWED_EXTENSIONS.contains(extension)) {
                bindingResult.rejectValue("imageFile", "invalid.imageFile",
                        "画像ファイルは jpg / jpeg / png / gif / webp / svg のみアップロードできます。");
                return;
            }

            try {
                String uploadedPath = saveImageFile(imageFile, extension);
                productForm.setImgPath(uploadedPath);
                productForm.setCurrentImgPath(uploadedPath);
            } catch (IOException e) {
                bindingResult.rejectValue("imageFile", "upload.failed",
                        "画像のアップロードに失敗しました。もう一度お試しください。");
            }
            return;
        }

        if (productForm.getCurrentImgPath() != null && !productForm.getCurrentImgPath().isBlank()) {
            productForm.setImgPath(productForm.getCurrentImgPath());
        } else {
            productForm.setImgPath(DEFAULT_IMAGE_PATH);
            productForm.setCurrentImgPath(DEFAULT_IMAGE_PATH);
        }
    }

    private String saveImageFile(MultipartFile imageFile, String extension) throws IOException {
        Path uploadPath = Paths.get(uploadDir, "products").toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String fileName = UUID.randomUUID().toString() + "." + extension.toLowerCase(Locale.ROOT);
        Path targetPath = uploadPath.resolve(fileName);

        try (InputStream inputStream = imageFile.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }

        return "/uploads/products/" + fileName;
    }

    private String getExtension(String fileName) {
        if (fileName == null || fileName.isBlank() || !fileName.contains(".")) {
            return null;
        }

        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}