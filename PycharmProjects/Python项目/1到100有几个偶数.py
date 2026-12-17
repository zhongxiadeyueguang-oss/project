count = 0
num = int(input("请输入一个数:"))
for i in range(1, num+1):
    if i % 2 == 0:
        count += 1
print(f"1到{num}有{count}个偶数")
