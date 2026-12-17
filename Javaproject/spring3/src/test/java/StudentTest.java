import com.kjl.dao.AcountDao;
import com.kjl.dao.StudentDao;
import com.kjl.mo.Acount;
import com.kjl.mo.Student;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.List;

public class StudentTest {
    ApplicationContext applicationContext=new
            ClassPathXmlApplicationContext("applicationContext-annotation.xml");
    StudentDao studentDao=(StudentDao) applicationContext.getBean("studentDao");
    @Test
    public void FindAllStudentTest() {

        List<Student> studentList = studentDao.findAll();
        // 循环输出集合中的对象
        for (Student student : studentList) {
            System.out.println(student);
        }
    }

    @Test
    public void FindlStudentByIdTest() {
        Long sid= Long.valueOf(202599771265L);

       Student student = studentDao.findById(sid);

            System.out.println(student);

    }
    @Test
    public void AddStudentTest() {
        Student student=new Student();
        student.setSid(202499313L);
        student.setSname("张莉");
        student.setSex("女");
        student.setHobbies("羽毛球");
        int n=studentDao.insert(student);
        if(n>0){
            System.out.println("成功插入"+n+"条数据");
        }else {
            System.out.println("插入失败");
        }

    }
    @Test
    public void UpdateStudentTest() {
        Student student=new Student();
        student.setSid(202499313L);
        student.setSname("赵燕");
        int n=studentDao.update(student);
               if(n>0){
            System.out.println("成功修改"+n+"条数据");
        }else {
            System.out.println("修改失败");
        }

    }
    @Test
    public void DeleteStudentByIdTest() {
        Long sid= Long.valueOf(202399418);

        int n = studentDao.delete(sid);

        if(n>0){
            System.out.println("成功删除"+n+"条数据");
        }else {
            System.out.println("删除失败");
        }

    }
}
