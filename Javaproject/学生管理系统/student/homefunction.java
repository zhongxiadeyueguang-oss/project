package student;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class homefunction {
    public static boolean login(ArrayList<user> list){
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("请输入用户名");
            String username = sc.next();
            System.out.println("请输入密码");
            String password = sc.next();
            String realcode = getCode();
            System.out.println("验证码为" + realcode);
            System.out.println("请输入验证码");
            String code = sc.next();
            int index = getIndex(list, username);
            if (index >= 0) {
                user user = list.get(index);
                if (password.equals(user.getPassword())) {
                    if (code.equals(realcode)) {
                        System.out.println("登陆成功");
                        studentindex.showIndex(user);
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
    public static boolean register(ArrayList<user> list){
        user u = new user();
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("请输入用户名");
            String username = sc.next();
            for(int i = 0;i<username.length(); i++){
                char c = username.charAt(i);
                if (!((c>='a' && c<='z') || (c>='A' && c<='Z') || (c>='0' && c<='9'))){
                    System.out.println("用户名格式错误");
                    return false;
                }
            }
            int count = 0;
            for(int i = 0;i<username.length(); i++){
                char c = username.charAt(i);
                if ((c>='a' && c<='z') || (c>='A' && c<='Z')){
                    count++;
                }
            }
            if (count==0||count>=18){
                System.out.println("用户名格式错误");
                return false;
            }else if (contain(list, username) == false) {
                if (username.length()<=15 && username.length()>=3){
                    u.setUsername(username);
                    break;
                }
                System.out.println("用户名格式错误");
                return false;
            }
        }

        while (true){
            System.out.println("请输入密码");
            String password = sc.next();
            System.out.println("请输入确认密码");
            String password2 = sc.next();
            if (password.equals(password2)){
                u.setPassword(password);
                break;
            }else {
                System.out.println("两次输入的密码不一致，请重新输入");
            }
        }

        while (true) {
            System.out.println("请输入身份证号");
            String ID = sc.next();
            if (ID.length() != 18) {
                System.out.println("身份证格式输入错误");
                return false;
            }
            if (ID.startsWith("0")) {
                System.out.println("身份证格式输入错误");
                return false;
            }
            for (int i = 0;i<ID.length()-1;i++){
                if (ID.charAt(i)<='0' && ID.charAt(i)>='9'){
                    System.out.println("身份证格式输入错误");
                    return false;
                }
            }
            if (ID.charAt(ID.length()-1) == 'x' || ID.charAt(ID.length()-1) == 'X' || (ID.charAt(ID.length()-1)>='0' && ID.charAt(ID.length()-1)<='9')) {
                u.setId_number(ID);
                break;
            }
        }

        while (true){
            System.out.println("请输入手机号");
            String phone = sc.next();
            if (phone.startsWith("0")) {
                System.out.println("手机号格式输入错误");
                return false;
            }
            if (phone.length() != 11) {
                System.out.println("手机号格式输入错误");
                return false;
            }
            for (int i = 0;i<phone.length();i++){
                if (phone.charAt(i)<='0' && phone.charAt(i)>='9'){
                    System.out.println("手机号格式输入错误");
                    return false;
                }
            }
            u.setPhonenumber(phone);
            break;
        }
        list.add(u);
        return true;
    }

    public static void forgetpassword(ArrayList<user> list){


    }
    public static boolean contain(ArrayList<user> list, String username){
//        for (int i = 0;i < list.size();i++){
//            student sid = list.get(i);
//            if (sid.equals(id)){
//                return true;
//            }
//        }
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
}
