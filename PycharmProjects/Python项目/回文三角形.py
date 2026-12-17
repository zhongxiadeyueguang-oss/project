a = int(input("请输入行数:"))
for i in range(1, a+1):
    print("\t" * (a-i), end="")
    for j in range(1, i+1):
        print(j, end="\t")
    for j in range(i-1, 0, -1):
        print(j, end="\t")
    print("")
