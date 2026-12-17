# 定义一个类，类名为Student
class Student:
    # 定义初始化构造方法，self是指向调用方法的对象(类对象自身)，指定三个参数
    def __init__(self, name, age, address):
        # 定义三个参数
        self.name = name
        self.age = age
        self.address = address
dict1 = {}
for j in range(1, 11):
    print(f"当前录入第{j}位学生信息，总共需录入10位学生信息")
    # 定义一个新对象stu，新的类Student传给对象，在类后面添加参数列表
    stu = Student(input("请输入学生姓名:"), input("请输入学生年龄:"), input("请输入学生住址:"))
    print(f"学生{j}信息录入完成,【学生姓名：{stu.name}，年龄：{stu.age}，地址：{stu.address}】")
    dict1[j - 1] = {'name': stu.name, 'age': stu.age, 'address': stu.address}
for i in range(10):
    print(dict1[i], "\n", end="")
