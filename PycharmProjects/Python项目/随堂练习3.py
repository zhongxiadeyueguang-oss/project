a = input("请输入一个字符串:")
b = "0123456789"
c = ""
for i in a:
    if i in b:
        c += i
print(c)
