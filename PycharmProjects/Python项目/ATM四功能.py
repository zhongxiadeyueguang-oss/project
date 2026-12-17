money = 5000000
name = input("请输入姓名:")
def menu():
    print(f"{name}，您好，欢迎来到黑马银行ATM，请选择操作:")
    print("查询余额  [输入1]")
    print("存款     [输入2]")
    print("取款     [输入3]")
    print("退出     [输入4]")
def enquire():
    print(f"周杰伦，您好，您的余额为{money}元")
def save():
    global money
    print("请输入您要存的金额:")
    save = int(input())
    money += save
    print(f"您的余额为:{money}")
def withdraw():
    global money
    print("请输入您要取款的金额:")
    withdraw = int(input())
    money -= withdraw
    print(f"您的余额为:{money}")
while(True):
    menu()
    case = int(input(""))
    if case == 1:
        enquire()
    elif case == 2:
        save()
    elif case == 3:
        withdraw()
    else:
        break