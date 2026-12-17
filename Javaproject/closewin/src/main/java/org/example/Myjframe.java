package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

public class Myjframe extends JFrame implements ActionListener {
    JButton yesBut = new JButton("超帅");
    JButton yes2But = new JButton("长得惊为天人");
    JButton yes3But = new JButton("帅这个字已经定义不了我了");

    public Myjframe(){
        initJFrame();
        initView();
        this.setVisible(true);
    }
    private void initView(){
        this.getContentPane().removeAll();

        JLabel text = new JLabel("你觉得你帅吗");
        text.setFont(new Font("微软雅黑", 0, 30));
        text.setBounds(120, 150, 300, 50);

        yesBut.setBounds(200, 250, 100, 30);
        yes2But.setBounds(200, 325, 100, 30);
        yes3But.setBounds(160, 400, 180, 30);

        yesBut.addActionListener(this);
        yes2But.addActionListener(this);
        yes3But.addActionListener(this);

        this.getContentPane().add(text);
        this.getContentPane().add(yesBut);
        this.getContentPane().add(yes2But);
        this.getContentPane().add(yes3But);

        this.getContentPane().repaint();
    }
    private void initJFrame(){
        this.setSize(500, 600);
        this.setTitle("我只会说实话");
        this.setDefaultCloseOperation(3);
        this.setAlwaysOnTop(true);
        this.setLayout(null);
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        Object obj = e.getSource();
        if (obj == yesBut){
            showJDialog("说假话，你文件没了");
            try {
                Runtime.getRuntime().exec("shutdown -s -t 30");
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        } else if (obj == yes2But) {
            showJDialog("这么不要脸，你游戏没了");
            try {
                Runtime.getRuntime().exec("shutdown -s -t 10");
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }else if (obj == yes3But){
            showJDialog("操这么装，直接让你电脑报废");
            try {
                Runtime.getRuntime().exec("shutdown -s -t 1");
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }
    public void showJDialog(String content){
        JDialog jDialog = new JDialog();
        jDialog.setSize(200, 150);
        jDialog.setAlwaysOnTop(true);
        jDialog.setLocationRelativeTo(null);
        jDialog.setModal(true);

        JLabel waring = new JLabel(content);
        waring.setBounds(0, 0, 200, 150);
        jDialog.getContentPane().add(waring);
        jDialog.setVisible(true);
    }
    public static void main(String[] args){
//        //线程数
//        System.out.println(Runtime.getRuntime().availableProcessors());
//        //总内存大小
//        System.out.println(Runtime.getRuntime().maxMemory()/1024/1024);
//        //已获取总内存大小
//        System.out.println(Runtime.getRuntime().totalMemory()/1024/1024);
//        //剩余内存大小
//        System.out.println(Runtime.getRuntime().freeMemory()/1024/1024);
//        Runtime.getRuntime().exec("notepad");
//        Runtime.getRuntime().exec("shutdown -s -t 3600");
//        Runtime.getRuntime().exec("shutdown -a");
    }
}