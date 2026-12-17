package com.teach;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class GameLogin extends JFrame implements ActionListener {
    private ArrayList<user> list;
    static JTextField username;
    static JTextField password;
    static JTextField identifycode;
    static String realcode;
    JButton outsetgame = new JButton("开始游戏");
    JButton register = new JButton("注册游戏");
    public GameLogin(ArrayList<user> list){
        this.list = list;
        this.setSize(650,650);
        this.setTitle("拼拼图登录");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(3);
        setLayout(null);
        realcode = getCode();
        JLabel us = new JLabel("用户名");
        JLabel ps = new JLabel("密码");
        JLabel icname = new JLabel("验证码");
        JLabel ic = new JLabel(realcode);
        us.setBounds(150, 150, 50, 50);
        ps.setBounds(150, 225, 50, 50);
        icname.setBounds(150, 300, 50, 50);
        ic.setBounds(460, 300, 50, 50);
        this.getContentPane().add(us);
        this.getContentPane().add(ps);
        this.getContentPane().add(icname);
        this.getContentPane().add(ic);
        username = new JTextField();
        password = new JTextField();
        identifycode = new JTextField();
        username.setBounds(200,150,300,50);
        password.setBounds(200,225,300,50);
        identifycode.setBounds(200,300,250,50);
        this.getContentPane().add(username);
        this.getContentPane().add(password);
        this.getContentPane().add(identifycode);

        outsetgame.setBounds(150,375,150,50);
        outsetgame.addActionListener(this);
        this.getContentPane().add(outsetgame);

        register.setBounds(350,375,150,50);
        register.addActionListener(this);
        this.getContentPane().add(register);

        JLabel background = new JLabel(new ImageIcon("C:\\Users\\ONLY\\Desktop\\th_16split\\puzzle_background_900.png"));
        background.setBounds(20, 0, 600, 600);
        this.getContentPane().add(background);
        this.setVisible(true);
    }
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == outsetgame){
            login(list, this);
//            GameLogin.this.dispose();
//            new GameFrame();
        }else if (source == register){
            GameLogin.this.dispose();
            new GameRegister(list);
        }
    }
    public static String getCode(){
        ArrayList<Character> list = new ArrayList<>();
        for (int i = 0;i<26;i++){
            list.add((char)('a'+i));
            list.add((char)('A'+i));
        }
        for (int i = 0;i<10;i++){
            list.add((char)(i+48));
        }
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0;i<4;i++){
            int index = random.nextInt(list.size());
            char c = list.get(index);
            sb.append(c);
        }
        return new String(sb);
    }
    public static boolean login(ArrayList<user> list, GameLogin loginWin){
        while (true) {
            int index = getIndex(list, username.getText());
            if (index >= 0) {
                user user = list.get(index);
                if (password.getText().equals(user.getPassword())) {
                    if (identifycode.getText().equals(realcode)) {
                        System.out.println("登陆成功");
                        loginWin.dispose();
                        new GameFrame(list);
                        break;
                    }else {
                        System.out.println("验证码输入错误，请重新登陆");
                    }
                }
                else {
                    System.out.println("密码输入错误");
                    return false;
                }
            }else {
                System.out.println("用户名不存在");
                return false;
            }
        }
        return false;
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
