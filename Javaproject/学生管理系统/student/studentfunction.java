package student;

import java.util.ArrayList;
import java.util.Scanner;

public class studentfunction {
    public static void addStudent(ArrayList<student> list){
        student s = new student();
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("请输入学生id");
            int id = sc.nextInt();
            if (contain(list, id) == false) {
                s.setId(id);
                break;
            }
        }

        System.out.println("请输入学生姓名");
        String name = sc.next();
        s.setName(name);

        System.out.println("请输入学生年龄");
        int age = sc.nextInt();
        s.setAge(age);

        System.out.println("请输入学生地址");
        String address = sc.next();
        s.setAddress(address);

        list.add(s);
    }
    public static void deleteStudent(ArrayList<student> list){
        Scanner sc = new Scanner(System.in);
        System.out.println("请输入你要删除的学生id");
        int id = sc.nextInt();
        int index = getIndex(list, id);
        if (index >= 0){
            list.remove(index);
            System.out.println("删除成功");
        }else {
            System.out.println("id不存在，删除失败");
        }
    }
    public static void updateStudent(ArrayList<student> list){
        Scanner sc = new Scanner(System.in);
        System.out.println("请输入你要修改的学生id");
        int id = sc.nextInt();
        int index = getIndex(list, id);
        if (index >= 0){
            student stu = list.get(index);
            System.out.println("请输入新姓名");
            String newname = sc.next();
            stu.setName(newname);
            System.out.println("请输入新年龄");
            int newage = sc.nextInt();
            stu.setAge(newage);
            System.out.println("请输入新地址");
            String newaddress = sc.next();
            stu.setAddress(newaddress);
        }else {
            System.out.println("id不存在");
        }
    }
    public static void selectStudent(ArrayList<student> list){
        System.out.println("id" + "\t\t" + "姓名" + "\t\t" + "年龄" + "\t\t" + "地址");
        if(list.size()==0){
            System.out.println("当前无学生信息，请重新查询");
        }
        for(int i = 0;i<list.size();i++){
            student student = list.get(i);

            System.out.println(student.getId() + "\t\t" + student.getName() + "\t\t" +student.getAge() + "\t\t" +student.getAddress());
        }
    }
    public static boolean contain(ArrayList<student> list, int id){
//        for (int i = 0;i < list.size();i++){
//            student sid = list.get(i);
//            if (sid.equals(id)){
//                return true;
//            }
//        }
        return getIndex(list,id) >= 0;
    }
    public static int getIndex(ArrayList<student> list, int id){
        for (int i = 0;i<list.size();i++){
            student stu = list.get(i);
            int sid = stu.getId();
            if (sid == id){
                return i;
            }
        }
        return -1;
    }
}
