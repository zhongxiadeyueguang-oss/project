a = input("请输入第一个字符串:")
b = input("请输入第二个字符串:")
for i in b:
    if i in a:
        a = a.replace(i, "", a.count(i))
print(a)
