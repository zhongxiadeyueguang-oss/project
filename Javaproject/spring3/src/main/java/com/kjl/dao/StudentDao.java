package com.kjl.dao;

import com.kjl.mo.Student;

import java.util.List;

public interface StudentDao {
    List<Student> findAll();

    Student findById(Long id);

    int insert(Student student);

    int update(Student student);

    int delete(Long id);
}
