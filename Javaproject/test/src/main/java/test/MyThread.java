package test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;

public class MyThread extends Thread {
    static BigDecimal money = BigDecimal.valueOf(100.00);
    static int count = 5;
    static final BigDecimal MIN= BigDecimal.valueOf(0.01);

    @Override
    public void run() {
        synchronized (MyThread.class){
            if (count==0){
                System.out.println(getName() + "没有抢到红包");
            }else {
                BigDecimal prize = BigDecimal.valueOf(0);
                if (count == 1) {
                    prize = money;
                } else {
                    double bound = money.subtract(BigDecimal.valueOf(count - 1).multiply(MIN)).doubleValue();
                    Random random = new Random();
                    prize = BigDecimal.valueOf(random.nextDouble(bound));
                }
                prize = prize.setScale(2, RoundingMode.HALF_UP);
                money = money.subtract(prize);
                count--;
                System.out.println(getName() + "抢到了" + prize + "元");
            }
        }
    }

    public static void main(String[] args) {
        MyThread t1 = new MyThread();
        MyThread t2 = new MyThread();
        MyThread t3 = new MyThread();
        MyThread t4 = new MyThread();
        MyThread t5 = new MyThread();
        t1.setName("1");
        t2.setName("2");
        t3.setName("3");
        t4.setName("4");
        t5.setName("5");

        t1.start();
        t2.start();
        t3.start();
        t4.start();
        t5.start();
    }
}