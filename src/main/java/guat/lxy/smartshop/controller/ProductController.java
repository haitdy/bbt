package guat.lxy.smartshop.controller;

import com.github.pagehelper.PageInfo;
import guat.lxy.smartshop.entity.Category;
import guat.lxy.smartshop.entity.Product;
import guat.lxy.smartshop.service.CategoryService;
import guat.lxy.smartshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Controller
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Value("${file.upload-dir:d:/prejacts/smart-shop/src/main/resources/static/goodsPic/}")
    private String uploadDir;

    // 商品列表（分页 + 搜索）
    // 商品列表（分页 + 搜索）
    @GetMapping("/list")
    public String list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer catId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            Model model) {

        // 获取当前用户角色
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_admin"));
        model.addAttribute("isAdmin", isAdmin);

        PageInfo<Product> pageInfo = productService.findByPage(pageNum, pageSize, name, catId, minPrice, maxPrice);
        model.addAttribute("pageInfo", pageInfo);

        List<Category> categoryList = categoryService.findAll();
        model.addAttribute("categoryList", categoryList);

        model.addAttribute("name", name);
        model.addAttribute("catId", catId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "product/list";
    }
    // 去新增页面
    @GetMapping("/add")
    public String toAdd(Model model) {
        List<Category> categoryList = categoryService.findAll();
        model.addAttribute("categoryList", categoryList);
        return "product/add";
    }

    // 新增商品
    @PostMapping("/add")
    public String add(Product product,
                      @RequestParam(value = "photoFile", required = false) MultipartFile photoFile) {
        // 处理图片上传
        if (photoFile != null && !photoFile.isEmpty()) {
            String filename = saveImage(photoFile);
            product.setPhotoUrl(filename);
        }
        productService.add(product);
        return "redirect:/product/list";
    }

    // 去编辑页面
    @GetMapping("/edit/{id}")
    public String toEdit(@PathVariable Integer id, Model model) {
        Product product = productService.findById(id);
        List<Category> categoryList = categoryService.findAll();
        model.addAttribute("product", product);
        model.addAttribute("categoryList", categoryList);
        return "product/edit";
    }

    // 修改商品
    @PostMapping("/edit")
    public String edit(Product product,
                       @RequestParam(value = "photoFile", required = false) MultipartFile photoFile) {
        // 处理图片上传
        if (photoFile != null && !photoFile.isEmpty()) {
            String filename = saveImage(photoFile);
            product.setPhotoUrl(filename);
        }
        productService.update(product);
        return "redirect:/product/list";
    }

    // 删除商品
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        productService.delete(id);
        return "redirect:/product/list";
    }

    // 单独上传商品图片（从列表页直接上传）
    @PostMapping("/uploadImage/{id}")
    @ResponseBody
    public String uploadImage(@PathVariable Integer id,
                              @RequestParam("photoFile") MultipartFile photoFile) {
        if (photoFile != null && !photoFile.isEmpty()) {
            String filename = saveImage(photoFile);
            if (filename != null) {
                Product product = productService.findById(id);
                product.setPhotoUrl(filename);
                productService.update(product);
                return filename;
            }
        }
        return "fail";
    }

    // 根据ID查商品（测试缓存用）
    @GetMapping("/{id}")
    @ResponseBody
    public Product getById(@PathVariable Integer id) {
        return productService.findById(id);
    }

    // 保存上传的图片到本地文件夹
    private String saveImage(MultipartFile file) {
        try {
            // 确保上传目录存在
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 生成唯一文件名：UUID + 原始扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString().substring(0, 8) + extension;

            // 保存文件
            File dest = new File(dir, newFilename);
            file.transferTo(dest);

            System.out.println("===== 图片上传成功: " + newFilename + " =====");
            return newFilename;
        } catch (IOException e) {
            System.out.println("===== 图片上传失败: " + e.getMessage() + " =====");
            return null;
        }
    }
}