package student;
import java.util.ArrayList;
import java.util.Scanner;

public class studentindex {
    public static void showIndex(user user) {
        ArrayList<student> list = new ArrayList<>();
        loop: while (true) {
            System.out.println("--------------------欢迎来到学生管理系统--------------------");
            System.out.println("------------------------1:添加学生------------------------");
            System.out.println("------------------------2:删除学生------------------------");
            System.out.println("------------------------3:修改学生------------------------");
            System.out.println("------------------------4:查询学生------------------------");
            Scanner scanner = new Scanner(System.in);
            int choose = scanner.nextInt();
            switch (choose) {
                case 1:
                    studentfunction.addStudent(list);
                    break;
                case 2:
                    studentfunction.deleteStudent(list);
                    break;
                case 3:
                    studentfunction.updateStudent(list);
                    break;
                case 4:
                    studentfunction.selectStudent(list);
                    break;
                case 5:
                    System.out.println("退出");
                    break loop;
                default:
                    System.out.println("没有这个选择");
            }
        }
    }
}
