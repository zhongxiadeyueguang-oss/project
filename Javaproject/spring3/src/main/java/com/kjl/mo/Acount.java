package com.kjl.mo;

public class Acount {
    private long sid;
    private String userName;
    private double balance;

    public Long getSid() {
        return sid;
    }

    public void setSid(Long sid) {
        this.sid = sid;
    }

    public String getuserName() {
        return userName;
    }

    public void setuserName(String userName) {
        this.userName = userName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    @Override
    public String toString() {
        return "Acount{" +
                "sid=" + sid +
                ", userName='" + userName + '\'' +
                ", balance=" + balance +
                '}';
    }
}
