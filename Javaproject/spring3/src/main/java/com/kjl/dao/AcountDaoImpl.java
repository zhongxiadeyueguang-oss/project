package com.kjl.dao;

import com.kjl.mo.Acount;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class AcountDaoImpl implements AcountDao{
    JdbcTemplate jdbcTemplate;

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Acount> queryAllAccount() {
        // 定义SQL语句
        String sql = "select * from account";
        // 创建一个新的BeanPropertyRowMapper对象
        RowMapper<Acount> rowMapper =
                new BeanPropertyRowMapper<Acount>(Acount.class);
        // 执行静态的SQL查询，并通过RowMapper返回结果
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public Acount queryAccountById(Long sid) {
        String sql = "select * from account where sid=?";
        Object[] objects=new Object[]{sid};
        // 创建一个新的BeanPropertyRowMapper对象
        RowMapper<Acount> rowMapper =
                new BeanPropertyRowMapper<Acount>(Acount.class);
        Acount account=jdbcTemplate.queryForObject(sql, rowMapper,objects);
        return account;
    }

    @Override
    public int addAccount(Acount acount) {
        //定义SQL语句
        String sql="insert into account(userName,balance) value(?,?)";
        Object[] objects=new Object[]{
                acount.getuserName(),
                acount.getBalance()
        };
        int num=jdbcTemplate.update(sql,objects);
        return num;
    }

    @Override
    public int updateAccount(Acount acount) {
        String sql = "update account set balance=? where sid=?";
        // 按顺序：新余额、要修改的sid
        Object[] params = {acount.getBalance(), acount.getSid()};
        return jdbcTemplate.update(sql, params);
    }
    @Override
    public int deleteAccount(Long sid) {
        String sql = "delete from account where sid=?";
        // 按顺序：新余额、要修改的sid
        Object[] objects=new Object[]{sid};
        return jdbcTemplate.update(sql, sid);
    }

    @Transactional(propagation = Propagation.REQUIRED,
            isolation = Isolation.DEFAULT, readOnly = false)
    public void transfer(String outUser, String inUser, Double money) {
        // 收款时，收款用户的余额=现有余额+所汇金额
        this.jdbcTemplate.update("update account set balance = balance +? "
                + "where userName = ?", money, inUser);
        // 模拟系统运行时的突发性问题
    //   int i = 1 / 0;
        // 汇款时，汇款用户的余额=现有余额-所汇金额
        this.jdbcTemplate.update("update account set balance = balance-? "
                + "where userName = ?", money, outUser);
    }
}
