package student;

import java.util.ArrayList;
import java.util.Scanner;

public class home {
    public static void main(String[] args){
        ArrayList<user> list = new ArrayList<>();
        while (true){
            Scanner sc = new Scanner(System.in);
            System.out.println("欢迎来到学生管理系统");
            System.out.println("请选择操作，1：登录。2：注册，3：忘记密码");
            int choose = sc.nextInt();
            switch (choose){
                case 1:
                    homefunction.login(list);
                    break;
                case 2:
                    homefunction.register(list);
                    break;
                case 3:
                    homefunction.forgetpassword(list);
                    break;
            }
        }
    }
}
