a = int(input("请输入一个数:"))
b = a
print(a, "=", end=" ")
while 1:
    for i in range(2, a):
        if b % i == 0:
            b /= i
            print(i, end=" * ")
            break
