package com.kjl.dao;

import com.kjl.mo.Acount;

import java.util.List;

public interface AcountDao {
    List<Acount> queryAllAccount();

    Acount queryAccountById(Long sid);

    int addAccount(Acount acount);

    int updateAccount(Acount acount);

    int deleteAccount(Long sid);
    public void transfer(String outUser,String inUser,Double money);
}
