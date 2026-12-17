import com.kjl.dao.AcountDao;
import com.kjl.dao.AcountDaoImpl;
import com.kjl.mo.Acount;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.List;

import static junit.framework.TestCase.assertNull;

public class test1 {
    ApplicationContext applicationContext=new
            ClassPathXmlApplicationContext("applicationContext-annotation.xml");
    AcountDao acountDao=(AcountDao) applicationContext.getBean("accountDao");
    @Test
    public void queryAllAccountTest() {
        // 执行findAllAccount()方法,获取Account对象的集合
        List<Acount> account = acountDao.queryAllAccount();
        // 循环输出集合中的对象
        for (Acount act : account) {
            System.out.println(act);
        }
    }
    @Test
    public void queryAccountByIdTest() {
        // 执行findAllAccount()方法,获取Account对象的集合
        Acount account = acountDao.queryAccountById(202599771265L);
        System.out.println(account);
    }
    @Test
    public void addAccounttest(){
        Acount acount=new Acount();
        acount.setuserName("刘泉林");
        acount.setBalance(5400);
        int n=acountDao.addAccount(acount);
        if(n>0){
            System.out.println("成功插入"+n+"条数据");
        }else {
            System.out.println("插入失败");
        }
    }

    @Test
    public void updateAccountTest() {
        // 1. 先创建一个 Acount 对象，用来传要更新的数据
        Acount acount = new Acount();
        acount.setSid(202599771474L);          // 要更新 sid=1 的账户
        acount.setBalance(50000.0);   // 把余额改成 500
        int result = acountDao.updateAccount(acount);
        System.out.println("更新成功，当前余额：" + acount.getBalance());
    }
    @Test
    public void deleteAccountTest() {
        Acount testAccount = new Acount();
        Long testid = 202599771474L;
        int result = acountDao.deleteAccount(testid);
        System.out.println("删除成功");
    }
    @Test
    public void testtarnsf() {

        // 调用实例中的转账方法
        acountDao.transfer("zhuyi", "liuli", 100.0);
        // 输出提示信息
        System.out.println("转账成功！");
    }

}
