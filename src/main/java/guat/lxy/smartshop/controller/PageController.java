package guat.lxy.smartshop.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    // 系统首页（主框架）
    @GetMapping("/")
    public String index(Model model) {
        // 获取当前登录用户的角色
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_admin"));

        // 把是否是管理员传到页面
        model.addAttribute("isAdmin", isAdmin);
        // 把用户名传到页面
        model.addAttribute("username", auth.getName());

        return "index";
    }

    // 欢迎页
    @GetMapping("/welcome")
    public String welcome() {
        return "welcome";
    }
}