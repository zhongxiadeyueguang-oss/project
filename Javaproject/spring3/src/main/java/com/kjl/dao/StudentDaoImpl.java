package com.kjl.dao;

import com.kjl.mo.Acount;
import com.kjl.mo.Student;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

public class StudentDaoImpl implements StudentDao{
    private JdbcTemplate jdbcTemplate;

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Student> findAll() {
        // 定义SQL语句
        String sql = "select * from student";
        // 创建一个新的BeanPropertyRowMapper对象
        RowMapper<Student> rowMapper =
                new BeanPropertyRowMapper<Student>(Student.class);
        // 执行静态的SQL查询，并通过RowMapper返回结果
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public Student findById(Long id) {
        // 定义SQL语句
        String sql = "select * from student where sid=?";
        Object[] objects=new Object[]{id};
        // 创建一个新的BeanPropertyRowMapper对象
        RowMapper<Student> rowMapper =
                new BeanPropertyRowMapper<Student>(Student.class);
        Student student=jdbcTemplate.queryForObject(sql, rowMapper,objects);
        return student;
    }

    @Override
    public int insert(Student student) {
        String sql = "insert into student values(?,?,?,?)";
        Object[] objects=new Object[]{
                student.getSid(),
                student.getSname(),
                student.getSex(),
                student.getHobbies()
        };
        int num=jdbcTemplate.update(sql,objects);
        return num;
    }

    @Override
    public int update(Student student) {
        String sql = "update student set sname=? where sid=?";
        Object[] objects=new Object[]{
                student.getSname(),
                student.getSid()
        };
        int num=jdbcTemplate.update(sql,objects);
        return num;
    }

    @Override
    public int delete(Long id) {
        String sql = "delete from student where sid=?";
        Object[] objects=new Object[]{id};
        int num=jdbcTemplate.update(sql,objects);
        return num;
    }
}
