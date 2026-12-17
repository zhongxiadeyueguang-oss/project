import com.dao.UserDao;
import com.pojo.User;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import java.util.List;

public class UserTest {
    ApplicationContext ctx = new ClassPathXmlApplicationContext("applicationContext.xml");
    UserDao dao = ctx.getBean(UserDao.class);

    @Test
    public void testList(){
        List<User> list = dao.selectAll();
        for(User u : list){
            System.out.println(u.getName()+" "+u.getAddress());
        }
    }
}