a = int(input("请输入一个数:"))
b = 0
for i in range(1, a):
    if a % i == 0:
        if b < i:
            b = i
print(a, "的最大公约数为", b)
