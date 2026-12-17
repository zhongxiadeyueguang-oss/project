package com.teach;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Scanner;

public class GameRegister extends JFrame implements ActionListener{
    static JTextField username;
    static JTextField password;
    private ArrayList<user> list;
    JButton returnlogin = new JButton("返回登录");
    JButton register = new JButton("注册");
    public GameRegister(ArrayList<user> list){
        this.list = list;
        this.setSize(650,650);
        this.setTitle("拼拼图注册");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(3);
        setLayout(null);

        JLabel us = new JLabel("用户名");
        JLabel ps = new JLabel("密码");
        us.setBounds(150, 150, 50, 50);
        ps.setBounds(150, 225, 50, 50);
        this.getContentPane().add(us);
        this.getContentPane().add(ps);
        username = new JTextField();
        password = new JTextField();
        username.setBounds(200,150,300,50);
        password.setBounds(200,225,300,50);
        this.getContentPane().add(username);
        this.getContentPane().add(password);

        register.setBounds(350,375,150,50);
        register.addActionListener(this);
        this.getContentPane().add(register);

        returnlogin.setBounds(150,375,150,50);
        returnlogin.addActionListener(this);
        this.getContentPane().add(returnlogin);

        JLabel background = new JLabel(new ImageIcon("C:\\Users\\ONLY\\Desktop\\th_16split\\puzzle_background_900.png"));
        background.setBounds(20, 0, 600, 600);
        this.getContentPane().add(background);
        this.setVisible(true);
    }
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == register){
            register(list);
//            GameLogin.this.dispose();
//            new GameFrame();
        }else if (source == returnlogin){
            GameRegister.this.dispose();
            new GameLogin(list);
        }
    }
    public static boolean register(ArrayList<user> list){
        user u = new user();
        u.setUsername(username.getText());
        u.setPassword(password.getText());
        list.add(u);
        return true;
    }
    public static boolean contain(ArrayList<user> list, String username){
        return getIndex(list, username) >= 0;
    }
    public static int getIndex(ArrayList<user> list, String username){
        for (int i = 0;i<list.size();i++){
            user un = list.get(i);
            String user = un.getUsername();
            if (user.equals(username)){
                return i;
            }
        }
        return -1;
    }
}
