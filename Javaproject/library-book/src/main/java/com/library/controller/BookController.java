package com.library.controller;

import com.library.entity.Book;
import com.library.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/book")
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping("/list")
    public String list(Model model,
                       @RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "20") int pageSize,
                       @RequestParam(required = false) String bookName,
                       @RequestParam(required = false) String author,
                       @RequestParam(required = false) String publisher,
                       @RequestParam(required = false) String bookType,
                       @RequestParam(required = false) String isbn) {

        List<Book> bookList = bookService.listBook(bookName, author, publisher, bookType, isbn, pageNum, pageSize);
        int total = bookService.countBook(bookName, author, publisher, bookType, isbn);
        int totalPage = (int) Math.ceil((double) total / pageSize);

        model.addAttribute("bookList", bookList);
        model.addAttribute("pageNum", pageNum);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("bookName", bookName);
        model.addAttribute("author", author);
        model.addAttribute("publisher", publisher);
        model.addAttribute("bookType", bookType);
        model.addAttribute("isbn", isbn);

        return "admin/bookList";
    }

    @GetMapping("/toAdd")
    public String toAdd() {
        return "admin/bookAdd";
    }

    @PostMapping("/add")
    public String add(Book book, Model model) {
        // 1.校验ISBN是否重复
        boolean exist = bookService.checkIsbnExists(book.getIsbn());
        if(exist){
            // 回显用户填写的表单数据
            model.addAttribute("book", book);
            // 错误提示信息
            model.addAttribute("errorMsg", "该isbn已被使用，请重新输入");
            // 返回新增页面，不执行新增
            return "admin/bookAdd";
        }
        // 无重复，正常保存
        book.setBStatus(1);
        bookService.addBook(book);
        return "redirect:/book/list?pageNum=1&pageSize=20";
    }

    @GetMapping("/delete")
    public String delete(Integer id,
                         @RequestParam(defaultValue = "1") int pageNum,
                         @RequestParam(defaultValue = "20") int pageSize,
                         @RequestParam(required = false) String bookName,
                         @RequestParam(required = false) String author,
                         @RequestParam(required = false) String publisher,
                         @RequestParam(required = false) String bookType,
                         @RequestParam(required = false) String isbn,
                         Model model) {

        int borrowNum = bookService.countBorrowByBookId(id);
        if (borrowNum > 0) {
            // 重新查询列表、分页数据，保证页面正常渲染
            List<Book> bookList = bookService.listBook(bookName, author, publisher, bookType, isbn, pageNum, pageSize);
            int total = bookService.countBook(bookName, author, publisher, bookType, isbn);
            int totalPage = (int) Math.ceil((double) total / pageSize);

            model.addAttribute("bookList", bookList);
            model.addAttribute("pageNum", pageNum);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("totalPage", totalPage);
            model.addAttribute("bookName", bookName);
            model.addAttribute("author", author);
            model.addAttribute("publisher", publisher);
            model.addAttribute("bookType", bookType);
            model.addAttribute("isbn", isbn);
            // 存入提示消息
            model.addAttribute("msg", "图书处于借阅中，无法删除");
            return "admin/bookList";
        }

        // 无借阅记录，执行删除，重定向刷新页面
        bookService.deleteBookById(id);
        return "redirect:/book/list?pageNum=" + pageNum +
                "&pageSize=" + pageSize +
                "&bookName=" + (bookName == null ? "" : bookName) +
                "&author=" + (author == null ? "" : author) +
                "&publisher=" + (publisher == null ? "" : publisher) +
                "&bookType=" + (bookType == null ? "" : bookType) +
                "&isbn=" + (isbn == null ? "" : isbn);
    }

    @GetMapping("/bookEdit")
    public String bookEdit(Integer id, Model model) {
        Book book = bookService.getById(id);
        model.addAttribute("book", book);
        return "admin/bookEdit";
    }
    @PostMapping("/edit")
    public String edit(Book book){
        bookService.updateBook(book);
        return "redirect:/book/list?pageNum=1&pageSize=20";
    }
}