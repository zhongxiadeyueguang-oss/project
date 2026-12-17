package com.library.controller;

import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.Reader;
import com.library.mapper.BookMapper;
import com.library.mapper.ReaderMapper;
import com.library.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@Controller
@RequestMapping("/borrow")
public class BorrowController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    @Autowired
    private BookMapper bookMapper;

    // 新增注入读者Mapper
    @Autowired
    private ReaderMapper readerMapper;

    /**
     * 借阅记录列表
     */
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) String readerId,
                       @RequestParam(required = false) String bookId,Model model) {
        int pageSize = 14;
        int offset = (pageNum - 1) * pageSize;
        List<BorrowRecord> list = borrowRecordService.listBorrow(offset, pageSize);
        if (status != null) {
            list.removeIf(record -> !record.getBrStatus().equals(status));
        }
        if (readerId != null && !"".equals(readerId.trim())) {
            list.removeIf(record -> !record.getReaderId().contains(readerId.trim()));
        }
        if (bookId != null && !"".equals(bookId.trim())) {
            list.removeIf(record -> !record.getBookId().contains(bookId.trim()));
        }
        int total = borrowRecordService.countBorrow();
        int totalPage = (total + pageSize - 1) / pageSize;

        model.addAttribute("list", list);
        model.addAttribute("pageNum", pageNum);
        model.addAttribute("totalPage", totalPage);
        return "admin/borrowList";
    }

    /**
     * 跳转借书页面
     */
    @GetMapping("/toAdd")
    public String toAdd() {
        return "admin/borrowAdd";
    }

    /**
     * 跳转还书页面
     */
    @GetMapping("/toReturn")
    public String toReturn() {
        return "admin/borrowReturn";
    }

    /**
     * 执行还书操作
     */
    @GetMapping("/doReturn")
    public String doReturn(@RequestParam String id, Model model) {
        try {
            Integer borrowId = Integer.valueOf(id);
            BorrowRecord record = borrowRecordService.getBorrowById(borrowId);

            // 记录不存在 或 已归还
            if (record == null || record.getBrStatus() != 1) {
                model.addAttribute("error", true);
                return "admin/borrowReturn";
            }

            // 正常还书逻辑
            borrowRecordService.returnBookById(borrowId);
            Book book = bookMapper.getBookByIsbn(record.getBookId());
            if (book != null) {
                book.setStock(book.getStock() + 1);
                bookMapper.updateBook(book);
            }
            return "redirect:/borrow/list";
        } catch (Exception e) {
            model.addAttribute("error", true);
            return "admin/borrowReturn";
        }
    }

    /**
     * 新增借书记录【已增加 读者+图书 双重校验】
     */
    @PostMapping("/add")
    public String addBorrow(BorrowRecord borrowRecord, Model model) {
        String readerId = borrowRecord.getReaderId();
        String bookIsbn = borrowRecord.getBookId();

        // 1. 校验读者ID 是否存在
        Reader reader = readerMapper.selectById(readerId);
        if (reader == null) {
            model.addAttribute("error", true);
            return "admin/borrowAdd";
        }

        // 2. 校验图书ISBN 是否存在
        Book book = bookMapper.getBookByIsbn(bookIsbn);
        if (book == null) {
            model.addAttribute("error", true);
            return "admin/borrowAdd";
        }

        // 3. 校验图书库存
        if (book.getStock() <= 0) {
            model.addAttribute("error", true);
            return "admin/borrowAdd";
        }

        // 4. 正常执行业务
        try {
            borrowRecord.setBookName(book.getBookName());
            borrowRecordService.addBorrow(borrowRecord);
            book.setStock(book.getStock() - 1);
            bookMapper.updateBook(book);
            return "redirect:/borrow/list";
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", true);
            return "admin/borrowAdd";
        } catch (Exception e) {
            model.addAttribute("error", true);
            return "admin/borrowAdd";
        }
    }

    /**
     * 删除借阅记录
     */
    @GetMapping("/delete")
    public String deleteBorrow(@RequestParam Integer id) {
        borrowRecordService.deleteBorrow(id);
        return "redirect:/borrow/list";
    }

    // 参数类型异常（还书ID非数字）
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleTypeError(Model model) {
        model.addAttribute("error", true);
        return "admin/borrowReturn";
    }

    // 数据库外键/约束异常（兜底）
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleSqlError(Model model) {
        model.addAttribute("error", true);
        return "admin/borrowAdd";
    }
}