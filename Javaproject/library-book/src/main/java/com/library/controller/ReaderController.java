package com.library.controller;

import com.library.entity.BorrowRecord;
import com.library.entity.Reader;
import com.library.entity.Book;
import com.library.mapper.BorrowRecordMapper;
import com.library.service.ReaderService;
import com.library.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/reader")
public class ReaderController {

    @Autowired
    private ReaderService readerService;

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    // 新增：注入图书业务层
    @Autowired
    private BookService bookService;

    // 跳转到读者登录页：webapp/reader/login.jsp
    @GetMapping("/toLogin")
    public String toLogin() {
        return "reader/login";
    }

    // 读者登录
    @PostMapping("/login")
    public String login(@RequestParam String readerId,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        // 根据账号查询读者信息
        Reader reader = readerService.getById(readerId);
        // 账号不存在
        if (reader == null) {
            model.addAttribute("msg", "用户ID或密码错误");
            return "reader/login";
        }
        // 账号存在，但状态禁用
        if (reader.getStatus() == 0) {
            model.addAttribute("msg", "账号已禁用");
            return "reader/login";
        }
        // 状态正常，校验密码
        if (reader.getPassword().equals(password)) {
            session.setAttribute("reader", reader);
            return "redirect:/reader/main";
        } else {
            // 密码错误
            model.addAttribute("msg", "用户ID或密码错误");
            return "reader/login";
        }
    }

    // 读者首页：webapp/reader/main.jsp
    @GetMapping("/main")
    public String main(Model model, HttpSession session) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/reader/toLogin";
        }
        model.addAttribute("reader", reader);
        int borrowCount = borrowRecordMapper.countBorrowingByReader(reader.getId());
        int overdueCount = borrowRecordMapper.countOverdueByReader(reader.getId(), new Date());
        model.addAttribute("borrowCount", borrowCount);
        model.addAttribute("overdueCount", overdueCount);
        return "reader/main";
    }

    // 个人信息页：webapp/reader/myInfo.jsp
    @GetMapping("/myInfo")
    public String myInfo(Model model, HttpSession session) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) return "redirect:/reader/toLogin";
        model.addAttribute("reader", reader);
        return "reader/myInfo";
    }

    @PostMapping("/updateInfo")
    public String updateInfo(@RequestParam String username,
                             @RequestParam String phone,
                             HttpSession session,
                             Model model) {
        // 校验登录状态
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/reader/toLogin";
        }

        // 校验账号是否重复（排除自身）
        Reader existReader = readerService.selectByUsername(username);
        if (existReader != null && !existReader.getId().equals(reader.getId())) {
            model.addAttribute("msg", "该登录账号已存在，请更换！");
            model.addAttribute("reader", reader);
            return "reader/myInfo";
        }

        // 更新对象数据
        reader.setUsername(username);
        reader.setPhone(phone);

        // 执行数据库更新
        readerService.updateReader(reader);
        // 同步刷新会话数据
        session.setAttribute("reader", reader);

        // 传递提示信息 + 最新用户数据到页面
        model.addAttribute("msg", "信息保存成功！");
        model.addAttribute("reader", reader);

        // 转发到当前页面，原地刷新，登录状态保持不变
        return "reader/myInfo";
    }

    // 修改密码页面：webapp/reader/updatePwd.jsp
    @GetMapping("/updatePwd")
    public String toUpdatePwd(HttpSession session) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) return "redirect:/reader/toLogin";
        return "reader/updatePwd";
    }

    // 提交修改密码
    @PostMapping("/updatePwd")
    public String updatePwd(@RequestParam String oldPwd,
                            @RequestParam String newPwd,
                            @RequestParam String rePwd,
                            HttpSession session,
                            Model model) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) return "redirect:/reader/toLogin";

        if (!reader.getPassword().equals(oldPwd)) {
            model.addAttribute("msg", "原密码错误");
            return "reader/updatePwd";
        }
        if (!newPwd.equals(rePwd)) {
            model.addAttribute("msg", "两次密码不一致");
            return "reader/updatePwd";
        }
        if (newPwd == null || newPwd.trim().length() < 6) {
            model.addAttribute("msg", "密码长度不能小于6位");
            return "reader/updatePwd";
        }

        // 新增：密码必须包含字母和数字
        String pwdReg = "^(?=.*[a-zA-Z])(?=.*\\d).+$";
        if (!newPwd.matches(pwdReg)) {
            model.addAttribute("msg", "密码必须同时包含字母和数字");
            return "reader/updatePwd";
        }

        boolean ok = readerService.updatePwd(reader.getId(), newPwd);
        if (ok) {
            session.invalidate();
            model.addAttribute("msg", "密码修改成功，请重新登录");
            return "reader/login";
        }
        model.addAttribute("msg", "密码修改失败");
        return "reader/updatePwd";
    }

    // 我的借阅：webapp/reader/myBorrow.jsp
    @GetMapping("/myBorrow")
    public String myBorrow(Model model,
                           HttpSession session,
                           @RequestParam(defaultValue = "1") int pageNum,
                           @RequestParam(defaultValue = "20") int pageSize) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) return "redirect:/reader/toLogin";

        int total = borrowRecordMapper.countByReaderId(reader.getId());
        int totalPage = (int) Math.ceil((double) total / pageSize);

        // 页码容错处理
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageNum > totalPage && totalPage > 0) {
            pageNum = totalPage;
        }

        int offset = (pageNum - 1) * pageSize;
        List<BorrowRecord> borrowList = borrowRecordMapper.listByReaderId(reader.getId(), offset, pageSize);

        model.addAttribute("borrowList", borrowList);
        model.addAttribute("pageNum", pageNum);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("totalPage", totalPage);

        return "reader/myBorrow";
    }

    // 图书查询：webapp/reader/bookList.jsp
    @GetMapping("/bookList")
    public String bookList(Model model,
                           HttpSession session,
                           @RequestParam(defaultValue = "1") int pageNum,
                           @RequestParam(defaultValue = "20") int pageSize,
                           @RequestParam(required = false) String bookName,
                           @RequestParam(required = false) String author,
                           @RequestParam(required = false) String publisher,
                           @RequestParam(required = false) String bookType,
                           @RequestParam(required = false) String isbn) {
        // 登录校验
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/reader/toLogin";
        }
        // 分页查询图书
        List<Book> bookList = bookService.listBook(bookName, author, publisher, bookType,isbn, pageNum, pageSize);
        int total = bookService.countBook(bookName, author, publisher, bookType, isbn);
        int totalPage = (int) Math.ceil((double) total / pageSize);

        // 把数据、分页、查询条件回传给页面
        model.addAttribute("bookList", bookList);
        model.addAttribute("pageNum", pageNum);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("bookName", bookName);
        model.addAttribute("author", author);
        model.addAttribute("publisher", publisher);
        model.addAttribute("bookType", bookType);

        return "reader/bookList";
    }

    // 退出登录
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            try {
                session.invalidate();
            } catch (Exception ignored) {}
        }
        return "redirect:/reader/toLogin";
    }

    @GetMapping("/list")
    public String list(Model model,
                       @RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "20") int pageSize,
                       @RequestParam(required = false) String id,
                       @RequestParam(required = false) String realName,
                       @RequestParam(required = false) Integer status) {
        List<Reader> readerList = readerService.listReader(id, realName, status, pageNum, pageSize);
        int total = readerService.countReader(id, realName, status);
        int totalPage = (int) Math.ceil((double) total / pageSize);
        model.addAttribute("readerList", readerList);
        model.addAttribute("pageNum", pageNum);
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("id", id);
        model.addAttribute("realName", realName);
        model.addAttribute("status", status);
        return "admin/readerList";
    }

    @GetMapping("/toAdd")
    public String toAdd() {
        return "admin/readerAdd";
    }

    @PostMapping("/add")
    public String add(Reader reader, Model model) {
        // 校验身份证是否已存在
        Reader existReader = readerService.selectByIdCard(reader.getId());
        if(existReader != null){
            model.addAttribute("msg", "该身份证已存在，请重新输入");
            // 回显已填写数据
            model.addAttribute("reader", reader);
            return "admin/readerAdd";
        }
        reader.setStatus(1);
        readerService.addReader(reader);
        return "redirect:/reader/list";
    }

    @GetMapping("/delete")
    public String delete(@RequestParam String id,
                         @RequestParam(defaultValue = "1") int pageNum,
                         @RequestParam(required = false) String searchId,
                         @RequestParam(required = false) String realName,
                         @RequestParam(required = false) Integer status,
                         Model model) {
        // 判断是否有未归还图书
        int borrowNum = borrowRecordMapper.countBorrowingByReader(id);
        if (borrowNum > 0) {
            model.addAttribute("msg", "该读者尚有借阅图书，无法删除");
            List<Reader> readerList = readerService.listReader(searchId, realName, status, pageNum, 20);
            int total = readerService.countReader(searchId, realName, status);
            int totalPage = (int) Math.ceil((double) total / 20);
            model.addAttribute("readerList", readerList);
            model.addAttribute("pageNum", pageNum);
            model.addAttribute("totalPage", totalPage);
            model.addAttribute("id", searchId);
            model.addAttribute("realName", realName);
            model.addAttribute("status", status);
            return "admin/readerList";
        }
        readerService.deleteReaderById(id);
        return "redirect:/reader/list?pageNum=" + pageNum
                + "&id=" + (searchId == null ? "" : searchId)
                + "&realName=" + (realName == null ? "" : realName)
                + "&status=" + (status == null ? "" : status);
    }

    @GetMapping("/readerEdit")
    public String readerEdit(@RequestParam String id, Model model) {
        // 查询是否有未归还图书
        int borrowNum = borrowRecordMapper.countBorrowingByReader(id);
        model.addAttribute("hasBorrow", borrowNum > 0);
        Reader reader = readerService.getById(id);
        model.addAttribute("reader", reader);
        return "admin/readerEdit";
    }

    @PostMapping("/edit")
    public String edit(Reader reader, Model model) {
        Reader oldReader = readerService.getById(reader.getId());
        int borrowNum = borrowRecordMapper.countBorrowingByReader(reader.getId());

        reader.setUsername(oldReader.getUsername());
        if (reader.getPassword() == null || reader.getPassword().trim().isEmpty()) {
            reader.setPassword(oldReader.getPassword());
        }

        if (borrowNum > 0) {
            reader.setStatus(oldReader.getStatus());
            model.addAttribute("msg", "该读者尚有借阅图书，状态无法修改，其他信息已保存");
        } else {
            model.addAttribute("msg", "读者信息修改成功");
        }

        readerService.updateReader(reader);
        model.addAttribute("msg", "修改成功");
        return "redirect:/reader/list";
    }
}