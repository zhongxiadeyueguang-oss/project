package com.teach;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Random;

public class GameFrame extends JFrame implements KeyListener {
    int[][] data = {{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}, {13, 14, 15, 16}};
    int[][] win = {{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}, {13, 14, 15, 16}};
    int x,y;
    int step = 0;
    private ArrayList<user> list;
    public GameFrame(ArrayList<user> list){
        this.list = list;
        initFrame();
        initMenu();
        initData();
        initImage();
        this.setVisible(true);
    }
    private void initFrame() {
        this.setSize(650,650);
        this.setTitle("拼拼图");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(3);
        setLayout(null);
        this.addKeyListener(this);
    }

    private void initMenu() {
        JMenuBar jMenuBar = new JMenuBar();
        JMenu function = new JMenu("功能");
        JMenu about = new JMenu("关于我们");

        JMenu replaceimg = new JMenu("更换图片");
        JMenuItem relay = new JMenuItem("重新游戏");
        JMenuItem relogin = new JMenuItem("重新登录");
        JMenuItem exit = new JMenuItem("关闭游戏");

        JMenuItem beautywoman = new JMenuItem("美女");
        JMenuItem sport = new JMenuItem("运动");
        JMenuItem animal = new JMenuItem("动物");
        replaceimg.add(beautywoman);
        replaceimg.add(sport);
        replaceimg.add(animal);

        JMenuItem publicnumber = new JMenuItem("公众号");
        function.add(replaceimg);
        function.add(relay);
        function.add(relogin);
        function.add(exit);

        about.add(publicnumber);

        jMenuBar.add(function);
        jMenuBar.add(about);

        this.setJMenuBar(jMenuBar);
        relogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                GameFrame.this.dispose();
                new GameLogin(list);
            }
        });
        relay.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                initData();
                initImage();
            }
        });
        exit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
//        beautywoman.addActionListener(new ActionListener() {
//            @Override
//            public void actionPerformed(ActionEvent e) {
//                System.exit(0);
//            }
//        });
//        exit.addActionListener(new ActionListener() {
//            @Override
//            public void actionPerformed(ActionEvent e) {
//                System.exit(0);
//            }
//        });
//        exit.addActionListener(new ActionListener() {
//            @Override
//            public void actionPerformed(ActionEvent e) {
//                System.exit(0);
//            }
//        });
    }
    private void initData(){
        Random random = new Random();
        for (int i = 0; i < 16; i++) {
            int i1 = random.nextInt(4);
            int j1 = random.nextInt(4);
            int i2 = random.nextInt(4);
            int j2 = random.nextInt(4);

            int temp = data[i1][j1];
            data[i1][j1] = data[i2][j2];
            data[i2][j2] = temp;
        }
    }
    private void initImage(){
        this.getContentPane().removeAll();
        JLabel stepCount = new JLabel("步数:" + step);
        stepCount.setBounds(100, 30, 100, 50);

        this.getContentPane().add(stepCount);

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                int num = data[i][j];
                if (num == 16){
                    x = i;
                    y = j;
                }
                JLabel jLabel = new JLabel(new ImageIcon("src\\th_16split\\" + num + ".png"));
                jLabel.setBounds(100 * j + 114, 100 * i + 93, 100, 100);
                jLabel.setBorder(new BevelBorder(BevelBorder.LOWERED));
                this.getContentPane().add(jLabel);
            }
        }
        JLabel background = new JLabel(new ImageIcon("src\\th_16split\\puzzle_background_900.png"));
        background.setBounds(20, 0, 600, 600);
        this.getContentPane().add(background);
        this.getContentPane().repaint();
        if (victory()){
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code==65){
            this.getContentPane().removeAll();
            JLabel jLabel = new JLabel(new ImageIcon("C:\\Users\\ONLY\\Desktop\\th_16split\\th.jpg"));
            jLabel.setBounds(114, 93, 400, 400);
            this.getContentPane().add(jLabel);
            JLabel background = new JLabel(new ImageIcon("C:\\Users\\ONLY\\Desktop\\th_16split\\puzzle_background_900.png"));
            background.setBounds(20, 0, 600, 600);
            this.getContentPane().add(background);
            this.getContentPane().repaint();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        //左37，上38，右39，下40
        int code = e.getKeyCode();
        if (code==37){
            if (y == 0){

            }else {
                data[x][y] = data[x][y - 1];
                data[x][y - 1] = 16;
                y--;
                step++;
                initImage();
            }
        }else if (code==38){
            if (x == 0){

            }else {
                data[x][y] = data[x - 1][y];
                data[x - 1][y] = 16;
                x--;
                step++;
                initImage();
            }
        } else if (code==39) {
            if (y==3){

            }else {
                data[x][y] = data[x][y+1];
                data[x][y+1] = 16;
                y++;
                step++;
                initImage();
            }
        }else if (code==40) {
            if (x==3){

            }else {
                data[x][y] = data[x+1][y];
                data[x+1][y] = 16;
                x++;
                step++;
                initImage();
            }
        }else if(code==65){
            this.initImage();

        }
    }
    public boolean victory(){
        int count = 0;
        for (int i = 0;i<data.length;i++){
            for (int j = 0;j<data.length;j++){
                if (data[i][j]==win[i][j]){
                    count++;
                    if (count==16) {
                        System.out.println("你赢了");
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
