package com.library.controller;

import com.library.entity.Admin;
import com.library.mapper.BorrowRecordMapper;
import com.library.mapper.ReaderMapper;
import com.library.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private ReaderMapper readerMapper;

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @GetMapping("/toLogin")
    public String toLogin() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        Admin admin = adminService.login(username, password);
        if (admin != null) {
            session.setAttribute("admin", admin);
            return "redirect:/admin/main";
        }
        model.addAttribute("msg", "账号或密码错误");
        return "admin/login";
    }

    @GetMapping("/main")
    public String main(Model model, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return "redirect:/admin/toLogin";
        }
        model.addAttribute("admin", admin);

        int readerCount = readerMapper.countTotal();
        model.addAttribute("readerCount", readerCount);

        int borrowingCount = borrowRecordMapper.countBorrowing();
        Map<String, Object> params = new HashMap<>();
        params.put("status", 1);
        params.put("now", new Date());
        int overdueCount = borrowRecordMapper.countOverdue(params);
        model.addAttribute("borrowingCount", borrowingCount);
        model.addAttribute("overdueCount", overdueCount);

        return "admin/main";
    }

    @GetMapping("/updatePwd")
    public String toUpdatePwd(HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return "redirect:/admin/toLogin";
        }
        return "admin/updatePwd";
    }

    @PostMapping("/updatePwd")
    public String updatePwd(@RequestParam String oldPwd,
                            @RequestParam String newPwd,
                            @RequestParam String rePwd,
                            HttpSession session,
                            Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) return "redirect:/admin/toLogin";

        // 原密码校验
        if (!admin.getPassword().equals(oldPwd)) {
            model.addAttribute("msg", "原密码输入错误");
            return "admin/updatePwd";
        }
        // 两次密码一致校验
        if (!newPwd.equals(rePwd)) {
            model.addAttribute("msg", "两次输入的密码不相同");
            return "admin/updatePwd";
        }
        // 长度校验
        if (newPwd == null || newPwd.trim().length() < 6) {
            model.addAttribute("msg", "密码不得小于6位");
            return "admin/updatePwd";
        }
        // 新增：必须同时包含字母 + 数字
        String regex = "^(?=.*[A-Za-z])(?=.*\\d).+$";
        if (!newPwd.matches(regex)) {
            model.addAttribute("msg", "密码必须同时包含字母和数字");
            return "admin/updatePwd";
        }

        boolean ok = adminService.updatePwd(admin.getId(), newPwd);
        if (ok) {
            session.invalidate();
            model.addAttribute("msg", "修改成功，请重新登录");
            return "admin/login";
        }
        model.addAttribute("msg", "修改失败");
        return "admin/updatePwd";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            try {
                session.invalidate();
            } catch (IllegalStateException e) {
            }
        }
        return "redirect:/admin/toLogin";
    }
}